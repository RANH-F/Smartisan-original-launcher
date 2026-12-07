package com.smartisanos.launcher.backup;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.os.UserHandle;

import com.smartisanos.launcher.model.LauncherItemKey;
import com.smartisanos.launcher.model.PackageState;
import com.smartisanos.launcher.model.PackageStateRepository;
import com.smartisanos.launcher.model.ProfileRepository;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RestoreMergePlanner {
    public static final class Plan {
        public int missingAppCount;
        public int preservedNewItemCount;
        public int preservedNewAppCount;
        public int preservedNewShortcutCount;
        public int folderCount;
        public int shortcutCount;
        public int missingIconPackCount;
        public int missingThemePackageCount;
    }

    private RestoreMergePlanner() {}

    public static Plan plan(Context context, BackupArchiveReader.ValidatedBackup backup) throws Exception {
        Plan plan = new Plan();
        JSONArray items = backup.layout.getJSONArray("items");
        HashSet<String> backupKeys = new HashSet<String>();
        AppIdentity apps = new AppIdentity(context);
        for (int i = 0; i < items.length(); i++) {
            JSONObject source = items.getJSONObject(i);
            if (isFolder(source)) {
                plan.folderCount++;
                continue; // FolderInfo is always restored; never counted as missing app
            }
            if (isShortcut(source)) plan.shortcutCount++;
            JSONObject item = LayoutSnapshotImporter.remapIdentity(context, source,
                    new LayoutSnapshotImporter.ImportResult());
            if (item == null) continue;
            boolean first = backupKeys.add(apps.key(item));
            if (isAppIcon(item) && !first) continue;
            if (isRestoreCandidate(item) && isMissingConfirmed(context, item)) plan.missingAppCount++;
        }
        SQLiteDatabase db = LayoutSnapshotExporter.database(false);
        Cursor cursor = db.query("table_iteminfos", null, null, null, null, null,
                "pageIndex ASC, cellIndex ASC, folderIndex ASC, _id ASC");
        try {
            while (cursor.moveToNext()) {
                JSONObject item = cursorRow(cursor);
                if (shouldPreserve(context, item, backupKeys, apps)) {
                    plan.preservedNewItemCount++;
                    if (isShortcut(item)) plan.preservedNewShortcutCount++;
                    else plan.preservedNewAppCount++;
                }
            }
        } finally { cursor.close(); }
        org.json.JSONArray iconRecords = backup.icons.optJSONArray("records");
        HashSet<String> missingPacks = new HashSet<String>();
        if (iconRecords != null) for (int i = 0; i < iconRecords.length(); i++) {
            String drawable = iconRecords.getJSONObject(i).optString("drawableName", "");
            if (drawable.startsWith("pack:")) {
                String pkg = drawable.substring(5);
                if (!packageInstalled(context, pkg)) missingPacks.add(pkg);
            }
        }
        plan.missingIconPackCount = missingPacks.size();
        String themePackage = backup.theme.optString("themePackage", "");
        plan.missingThemePackageCount = ThemeBackupCodec.isThemePackageAvailable(context, themePackage) ? 0 : 1;
        return plan;
    }

    static boolean shouldPreserve(Context context, JSONObject item, Set<String> keys,
                                  AppIdentity apps) {
        if (!isRestoreCandidate(item)) return false;
        String key = apps.key(item);
        if (keys.contains(key) || isMissingConfirmed(context, item)) return false;
        if (isAppIcon(item)) keys.add(key);
        return true;
    }

    static boolean isAppIcon(JSONObject item) {
        return item.optInt("itemType", -1) == 0 && hasComponent(item) && !isShortcut(item);
    }

    /** Resolves obsolete activity names only when Android exposes one launcher entry for that user. */
    static final class AppIdentity {
        private final Context context;
        private final ProfileRepository profiles;
        private final Map<String, String> soleComponents = new HashMap<String, String>();

        AppIdentity(Context context) {
            this.context = context;
            profiles = new ProfileRepository(context);
        }

        String key(JSONObject item) {
            if (!isAppIcon(item)) return stableKey(item);
            return targetUserId(item) + "|" + item.optString("packageName", "") + "|"
                    + componentClass(item);
        }

        void updateComponent(JSONObject item) throws Exception {
            if (!isAppIcon(item)) return;
            String name = liveClass(item);
            if (name != null) item.put("componentName", name);
        }

        private String componentClass(JSONObject item) {
            String live = liveClass(item);
            return live == null ? savedClass(item) : live;
        }

        private String liveClass(JSONObject item) {
            String pkg = item.optString("packageName", "");
            int userId = targetUserId(item);
            String key = userId + "|" + pkg;
            if (!soleComponents.containsKey(key)) {
                soleComponents.put(key, soleComponent(pkg, userId));
            }
            return soleComponents.get(key);
        }

        private String soleComponent(String pkg, int userId) {
            if (context == null) return null;
            try {
                LauncherApps apps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
                UserHandle user = profiles.userForLegacyId(userId);
                if (apps == null || user == null) return null;
                List<LauncherActivityInfo> activities = apps.getActivityList(pkg, user);
                if (activities == null || activities.size() != 1 || activities.get(0) == null) return null;
                ComponentName name = activities.get(0).getComponentName();
                if (name == null || !pkg.equals(name.getPackageName())
                        || !apps.isActivityEnabled(name, user)) return null;
                return name.getClassName();
            } catch (RuntimeException ignored) {
                return null;
            }
        }

        private static String savedClass(JSONObject item) {
            String pkg = item.optString("packageName", "");
            String saved = item.optString("componentName", "");
            ComponentName name = ComponentName.unflattenFromString(saved);
            if (name != null && pkg.equals(name.getPackageName())) return name.getClassName();
            return saved.startsWith(".") ? pkg + saved : saved;
        }
    }

    static boolean isInstalled(Context context, JSONObject item) {
        PackageState state = packageState(context, item);
        return state == PackageState.PRESENT || state == PackageState.DISABLED;
    }

    static boolean isMissingConfirmed(Context context, JSONObject item) {
        return packageState(context, item) == PackageState.REMOVED_CONFIRMED;
    }

    private static PackageState packageState(Context context, JSONObject item) {
        if (!isRestoreCandidate(item)) return PackageState.PRESENT;
        ProfileRepository profiles = new ProfileRepository(context);
        // Current DB rows and remapped archive/pending rows use the target legacy id.
        // A backup source serial must never be used as this device's runtime identity.
        UserHandle user = profiles.userForLegacyId(targetUserId(item));
        long serial = profiles.serialFor(user);
        if (item.has("targetProfileSerial") && item.optLong("targetProfileSerial", -1L) != serial)
            return PackageState.UNKNOWN;
        LauncherItemKey key = new LauncherItemKey(serial, item.optString("packageName", ""),
                item.optString("componentName", ""));
        return new PackageStateRepository(context, profiles).query(key, user, false).state;
    }

    static String stableKey(JSONObject item) {
        String shortcut = shortcutIdentity(item);
        if (shortcut.length() != 0) {
            // A pinned shortcut's component is the bridge Activity and may differ across
            // releases.  Package + shortcut id + profile is its stable original identity.
            return "shortcut|" + shortcut;
        }
        return targetUserId(item) + "|" + item.optString("packageName", "") + "|"
                + item.optString("componentName", "") + "||"
                + item.optInt("itemType", -1);
    }

    static boolean hasComponent(JSONObject item) {
        return item.optString("packageName", "").length() != 0
                && item.optString("componentName", "").length() != 0;
    }

    /**
     * Returns true if this item is a Smartisan Launcher FolderInfo (itemType == 2).
     *
     * FolderInfo is a Launcher-internal structure object, NOT an installed Android app.
     * It MUST never go through PackageManager.isInstalled() or pending_items.json.
     * It is always restored unconditionally as a structural row in table_iteminfos.
     */
    static boolean isFolder(JSONObject item) {
        return item.optInt("itemType", -1) == 2;
    }

    /**
     * Returns true only for items whose presence depends on an installed Android package.
     *
     * FolderInfo is explicitly excluded: it is a Launcher-internal object, not an app.
     * Only items that pass this check are eligible for isInstalled() or pending_items.
     */
    static boolean isRestoreCandidate(JSONObject item) {
        if (isFolder(item)) return false;
        // Original QuickLaunch rows may intentionally omit componentName; their
        // package/shortcut/profile identity is still sufficient to merge safely.
        return hasComponent(item) || isShortcut(item);
    }

    static boolean isShortcut(JSONObject item) {
        String intent = item.optString("intent", "");
        return intent.contains("shortcut_id") || intent.contains("shortcutId")
                || intent.contains("android.intent.extra.shortcut.ID")
                || intent.contains("smartisan.shortcut.id");
    }

    private static String shortcutIdentity(JSONObject item) {
        if (!isShortcut(item)) return "";
        String packageName = item.optString("packageName", "");
        String shortcutId = item.optString("data1", "");
        long userSerial = Long.MIN_VALUE;
        try {
            Intent intent = Intent.parseUri(item.optString("intent", ""), 0);
            String sourcePackage = intent.getStringExtra("smartisan.shortcut.package");
            if (sourcePackage != null && sourcePackage.length() != 0) packageName = sourcePackage;
            String sourceId = intent.getStringExtra("smartisan.shortcut.id");
            if (sourceId == null || sourceId.length() == 0) sourceId = intent.getStringExtra("shortcut_id");
            if (sourceId != null && sourceId.length() != 0) shortcutId = sourceId;
            userSerial = intent.getLongExtra("smartisan.shortcut.user_serial", Long.MIN_VALUE);
        } catch (Throwable ignored) {
            // Older original shortcuts still have data1 and the database user column.
        }
        if (packageName.length() == 0 || shortcutId.length() == 0) return "";
        long profile = userSerial != Long.MIN_VALUE ? userSerial : targetUserId(item);
        return packageName + "|" + shortcutId + "|" + profile;
    }

    private static int targetUserId(JSONObject item) {
        return Math.max(0, item.optInt("user", 0));
    }

    static JSONObject cursorRow(Cursor cursor) throws Exception {
        JSONObject row = new JSONObject();
        for (int i = 0; i < cursor.getColumnCount(); i++) {
            if (cursor.isNull(i) || cursor.getType(i) == Cursor.FIELD_TYPE_BLOB) continue;
            if (cursor.getType(i) == Cursor.FIELD_TYPE_INTEGER) row.put(cursor.getColumnName(i), cursor.getLong(i));
            else if (cursor.getType(i) == Cursor.FIELD_TYPE_FLOAT) row.put(cursor.getColumnName(i), cursor.getDouble(i));
            else row.put(cursor.getColumnName(i), cursor.getString(i));
        }
        return row;
    }

    private static boolean packageInstalled(Context context, String pkg) {
        try { context.getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (Throwable ignored) { return false; }
    }
}
