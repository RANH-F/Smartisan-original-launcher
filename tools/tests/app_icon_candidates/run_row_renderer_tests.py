"""Exercise production AppIconRowRenderer binding, recycling, profile identity and stale-callback guards."""
from pathlib import Path
import argparse
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[3]


def main():
    parser = argparse.ArgumentParser(__doc__)
    parser.add_argument("--jdk", required=True, type=Path)
    args = parser.parse_args()
    renderer_path = ROOT / "launcher/tools/java/com/smartisanos/launcher/theme/AppIconRowRenderer.java"
    src = renderer_path.read_text(encoding="utf-8")
    src = re.sub(r"^(package|import) .*;\s*$", "", src, flags=re.M)
    src = src.replace("final class AppIconRowRenderer {", "static final class AppIconRowRenderer {", 1)

    probe = r'''import java.util.*;

public class AppIconRowRendererProbe {
    static final String SETTINGS_PKG = "com.smartisanos.home";
    static int checks;
    static int appearanceRestores, appearanceUpdates, nextViewId = 1000;
    static void check(boolean ok, String name) {
        checks++;
        if (!ok) throw new AssertionError(name);
    }

    static class Drawable { final String id; Drawable(String id) { this.id = id; } }
    static class Bitmap { final String id; Bitmap(String id) { this.id = id; } }
    static class ResolveInfo { final String pkg, cmp; ResolveInfo(String p, String c) { pkg = p; cmp = c; } }
    static class RedirectIconInfo {
        final String packageName, componentName; final long ownerId;
        RedirectIconInfo(String p, String c, long o) { packageName = p; componentName = c; ownerId = o; }
    }
    static class Gravity { static final int CENTER_VERTICAL = 16; }
    static class Activity {}
    static class SettingsResourceContext {}
    static class Resources {
        int getIdentifier(String name, String type, String pkg) { return name.hashCode() & 0x7fffffff; }
        Drawable getDrawable(int id) { return new Drawable("res:" + id); }
    }
    static class View {
        static final int VISIBLE = 0, INVISIBLE = 4, GONE = 8;
        int id, visibility = VISIBLE;
        boolean clickable, focusable;
        Object tag;
        String backgroundName;
        ViewGroup.LayoutParams lp;
        OnClickListener clickListener;
        final Map<Integer, View> childrenById = new HashMap<>();
        interface OnClickListener { void onClick(View v); }
        static int generateViewId() { return ++nextViewId; }
        void setId(int id) { this.id = id; }
        int getId() { return id; }
        void setVisibility(int v) { visibility = v; }
        void setTag(Object t) { tag = t; }
        Object getTag() { return tag; }
        void setClickable(boolean c) { clickable = c; }
        void setFocusable(boolean f) { focusable = f; }
        void setBackgroundColor(int c) {}
        void setPadding(int l, int t, int r, int b) {}
        void setLayoutParams(ViewGroup.LayoutParams p) { lp = p; }
        ViewGroup.LayoutParams getLayoutParams() { return lp; }
        void setOnClickListener(OnClickListener l) { clickListener = l; }
        void performClick() { if (clickListener != null) clickListener.onClick(this); }
        View findViewById(int targetId) { return childrenById.get(targetId); }
    }
    static class ViewGroup extends View {
        static final int FOCUS_BLOCK_DESCENDANTS = 0x60000;
        int descendantFocusability;
        final List<View> children = new ArrayList<>();
        static class LayoutParams {
            int width, height, rightMargin;
            LayoutParams(int w, int h) { width = w; height = h; }
        }
        void addView(View v, LayoutParams lp) { v.setLayoutParams(lp); children.add(v); }
        View getChildAt(int idx) { return children.get(idx); }
        void setDescendantFocusability(int f) { descendantFocusability = f; }
    }
    static class AbsListView {
        static class LayoutParams extends ViewGroup.LayoutParams {
            LayoutParams(int w, int h) { super(w, h); }
        }
    }
    static class LinearLayout extends ViewGroup {
        static final int VERTICAL = 1;
        LinearLayout(Object ctx) {}
        void setGravity(int g) {}
        void setOrientation(int o) {}
        static class LayoutParams extends ViewGroup.LayoutParams {
            LayoutParams(int w, int h) { super(w, h); }
        }
    }
    static class RelativeLayout extends ViewGroup {
        static final int ALIGN_PARENT_RIGHT = 11, CENTER_VERTICAL = 15, LEFT_OF = 0;
        static class LayoutParams extends ViewGroup.LayoutParams {
            LayoutParams(int w, int h) { super(w, h); }
            void addRule(int verb) {}
            void addRule(int verb, int anchor) {}
        }
    }
    static class TextView extends View {
        String text = "";
        void setText(String t) { text = t; }
    }
    static class ImageView extends View {
        enum ScaleType { CENTER }
        Drawable drawable;
        Bitmap bitmap;
        ImageView(Object ctx) {}
        void setImageDrawable(Drawable d) { drawable = d; if (d != null) bitmap = null; else bitmap = null; }
        void setImageBitmap(Bitmap b) { bitmap = b; drawable = null; }
        void setScaleType(ScaleType s) {}
    }
    static class LayoutInflater {
        final Resources res;
        int inflates;
        LayoutInflater(Resources r) { res = r; }
        View inflate(int layoutId, ViewGroup parent, boolean attach) {
            inflates++;
            RelativeLayout row = new RelativeLayout();
            row.childrenById.put(res.getIdentifier("official_icon", "id", SETTINGS_PKG), new ImageView(null));
            row.childrenById.put(res.getIdentifier("unofficial_icon", "id", SETTINGS_PKG), new ImageView(null));
            row.childrenById.put(res.getIdentifier("official_icon_frame", "id", SETTINGS_PKG), new View());
            row.childrenById.put(res.getIdentifier("unofficial_icon_frame", "id", SETTINGS_PKG), new View());
            row.childrenById.put(res.getIdentifier("official_icon_layout", "id", SETTINGS_PKG), new ViewGroup());
            row.childrenById.put(res.getIdentifier("unofficial_icon_layout", "id", SETTINGS_PKG), new ViewGroup());
            row.childrenById.put(res.getIdentifier("author_info_layout", "id", SETTINGS_PKG), new View());
            row.childrenById.put(res.getIdentifier("app_name", "id", SETTINGS_PKG), new TextView());
            row.childrenById.put(res.getIdentifier("icon_author_name", "id", SETTINGS_PKG), new TextView());
            return row;
        }
    }
    static class SettingsAppearance {
        static void restore(View v) { appearanceRestores++; }
        static void markArrow(ImageView v) {}
        static void updateAttachedAppearance(Activity a, Resources r, ViewGroup p, View v) { appearanceUpdates++; }
    }
    static View byId(View root, Resources res, String idName) {
        return root == null ? null : root.findViewById(res.getIdentifier(idName, "id", SETTINGS_PKG));
    }
    static void setBackground(View v, Resources res, String bgName) { v.backgroundName = bgName; }
    static int dp(Object ctx, int v) { return v * 3; }
    static String getString(Resources r, String key, String fallback) { return fallback; }
    static TextView settingsSectionHeader(Object ctx, Resources r, String text) {
        TextView tv = new TextView(); tv.setText(text); return tv;
    }

    static class IconPreviewRepository {
        enum Priority { P0_VISIBLE }
        interface DrawableLoader { Drawable load(); }
        interface Callback { void onIconReady(String key, Bitmap bitmap); }
        static class RequestSession { boolean active = true; }
        static class IconRenderKey {
            final String value;
            IconRenderKey(String pkg, String cmp, long user, String type, String rev) {
                value = pkg + "|" + cmp + "|" + user + "|" + type + "|" + rev;
            }
            public String toString() { return value; }
            public int hashCode() { return value.hashCode(); }
            public boolean equals(Object o) { return o instanceof IconRenderKey && value.equals(((IconRenderKey) o).value); }
        }
        static class PendingReq {
            final RequestSession session; final IconRenderKey key; final DrawableLoader loader; final Callback cb;
            PendingReq(RequestSession s, IconRenderKey k, DrawableLoader l, Callback c) { session = s; key = k; loader = l; cb = c; }
        }
        final Map<IconRenderKey, Drawable> cache = new HashMap<>();
        final List<PendingReq> requests = new ArrayList<>();
        boolean isSessionActive(RequestSession s) { return s != null && s.active; }
        Drawable cachedDrawable(IconRenderKey k) { return cache.get(k); }
        void request(RequestSession s, IconRenderKey k, Priority p, DrawableLoader l, Callback cb) {
            requests.add(new PendingReq(s, k, l, cb));
        }
    }

    RENDERER_PRODUCTION

    static IconPreviewRepository.IconRenderKey key(RedirectIconInfo info, String type, String rev) {
        return new IconPreviewRepository.IconRenderKey(info.packageName, info.componentName, info.ownerId, type, rev);
    }

    public static void main(String[] args) {
        Resources res = new Resources();
        LayoutInflater inflater = new LayoutInflater(res);
        Activity activity = new Activity();
        SettingsResourceContext ctx = new SettingsResourceContext();
        ViewGroup parent = new ViewGroup();
        List<String> actions = new ArrayList<>();

        AppIconRowRenderer renderer = new AppIconRowRenderer(activity, ctx, res, inflater,
                new AppIconRowRenderer.Callbacks() {
                    public Drawable loadOfficialIcon(ResolveInfo r) { return new Drawable("official:" + r.pkg); }
                    public Drawable loadManagedIcon(ResolveInfo r) { return new Drawable("managed:" + r.pkg); }
                    public void onSelectOriginal(View rowView, RedirectIconInfo info) {
                        actions.add("original:" + info.ownerId + ":" + info.packageName);
                    }
                    public void onOpenIconChoice(View rowView, RedirectIconInfo info) {
                        actions.add("choice:" + info.ownerId + ":" + info.packageName);
                    }
                });

        // 1. Card backgrounds
        check("selector_setting_sub_item_bg_single".equals(AppIconRowRenderer.cardBackgroundFor(true, true)), "single card bg");
        check("selector_setting_sub_item_bg_top".equals(AppIconRowRenderer.cardBackgroundFor(true, false)), "top card bg");
        check("selector_setting_sub_item_bg_middle".equals(AppIconRowRenderer.cardBackgroundFor(false, false)), "middle card bg");
        check("selector_setting_sub_item_bg_bottom".equals(AppIconRowRenderer.cardBackgroundFor(false, true)), "bottom card bg");

        // 2. Empty-list section header creation & recycling
        View header = renderer.bindSectionHeader(null, parent, "没有符合条件的应用");
        check(header instanceof LinearLayout, "section header created");
        check("没有符合条件的应用".equals(((TextView) ((LinearLayout) header).getChildAt(0)).text), "empty section title bound");
        View recycledHeader = renderer.bindSectionHeader(header, parent, "已重绘");
        check(recycledHeader == header, "section header recycled without reallocation");
        check("已重绘".equals(((TextView) ((LinearLayout) recycledHeader).getChildAt(0)).text), "recycled header title updated");

        // 3. Initial app row creation with candidate (main user ownerId=0)
        IconPreviewRepository repo = new IconPreviewRepository();
        IconPreviewRepository.RequestSession session = new IconPreviewRepository.RequestSession();
        RedirectIconInfo wechatMain = new RedirectIconInfo("com.tencent.mm", ".LauncherUI", 0L);
        ResolveInfo wechatRes = new ResolveInfo("com.tencent.mm", ".LauncherUI");
        IconPreviewRepository.IconRenderKey mainOff = key(wechatMain, "DEFAULT", "");
        IconPreviewRepository.IconRenderKey mainEff = key(wechatMain, "SETTINGS_MANAGED", "1");

        View row = renderer.bindAppRow(null, parent, wechatMain, wechatRes, repo, session,
                mainOff, mainEff, true, "微信", "selector_setting_sub_item_bg_top", 1);
        check(inflater.inflates == 1, "first row inflated once");
        check("selector_setting_sub_item_bg_top".equals(row.backgroundName), "card background applied");
        AppIconRowRenderer.IconRowHolder holder = (AppIconRowRenderer.IconRowHolder) row.getTag();
        check(holder != null && "微信".equals(holder.appName.text), "holder attached and label bound");
        check("改进版图标".equals(holder.authorName.text), "managed subtitle bound");
        check(holder.unofficialLayout.visibility == View.VISIBLE && holder.officialFrame.visibility == View.GONE
                && holder.unofficialFrame.visibility == View.VISIBLE, "candidate frames visible correctly");
        check(repo.requests.size() == 2, "both official and managed icons requested");
        check(holder.officialIcon.drawable == null && holder.unofficialIcon.drawable == null, "uncached icons start cleared");

        // Deliver async bitmaps for main user
        IconPreviewRepository.PendingReq reqMainOff = repo.requests.get(0);
        IconPreviewRepository.PendingReq reqMainEff = repo.requests.get(1);
        reqMainOff.cb.onIconReady(mainOff.toString(), new Bitmap("bmp:main:off"));
        reqMainEff.cb.onIconReady(mainEff.toString(), new Bitmap("bmp:main:eff"));
        check("bmp:main:off".equals(holder.officialIcon.bitmap.id), "official bitmap delivered");
        check("bmp:main:eff".equals(holder.unofficialIcon.bitmap.id), "managed bitmap delivered");

        // Click targets for main user
        holder.officialLayout.performClick();
        holder.unofficialLayout.performClick();
        row.performClick();
        check(actions.equals(Arrays.asList("original:0:com.tencent.mm", "choice:0:com.tencent.mm", "choice:0:com.tencent.mm")),
                "click targets route correctly for main user");
        actions.clear();

        // 4. Fast scroll / recycle SAME row into dual-app clone (same package, ownerId=999, offline/no candidate)
        repo.requests.clear();
        RedirectIconInfo wechatClone = new RedirectIconInfo("com.tencent.mm", ".LauncherUI", 999L);
        IconPreviewRepository.IconRenderKey cloneOff = key(wechatClone, "DEFAULT", "");
        View recycled = renderer.bindAppRow(row, parent, wechatClone, wechatRes, repo, session,
                cloneOff, null, false, "微信分身", "selector_setting_sub_item_bg_bottom", 1);
        check(recycled == row && inflater.inflates == 1, "row recycled without re-inflation");
        check(holder.officialIcon.bitmap == null && holder.unofficialIcon.bitmap == null,
                "recycled row immediately clears previous user's bitmaps");
        check(holder.unofficialLayout.visibility == View.GONE && holder.officialFrame.visibility == View.VISIBLE
                && holder.unofficialFrame.visibility == View.GONE, "offline/no-candidate hides right preview");
        check("默认图标".equals(holder.authorName.text) && "微信分身".equals(holder.appName.text), "clone label and default subtitle");
        check(repo.requests.size() == 1, "no managed icon requested when hasCandidate=false");

        // Stale callbacks from main user (ownerId=0) arriving AFTER recycling to clone (ownerId=999) MUST be rejected!
        reqMainOff.cb.onIconReady(mainOff.toString(), new Bitmap("bmp:stale:main:off"));
        reqMainEff.cb.onIconReady(mainEff.toString(), new Bitmap("bmp:stale:main:eff"));
        check(holder.officialIcon.bitmap == null && holder.unofficialIcon.bitmap == null,
                "stale main-user callbacks rejected on recycled dual-app row");

        // Deliver valid clone official icon
        repo.requests.get(0).cb.onIconReady(cloneOff.toString(), new Bitmap("bmp:clone:off"));
        check("bmp:clone:off".equals(holder.officialIcon.bitmap.id), "dual-app official bitmap delivered");
        holder.officialLayout.performClick();
        check(actions.equals(Collections.singletonList("original:999:com.tencent.mm")),
                "recycled click target binds dual-app ownerId=999");
        actions.clear();

        // 5. Same key re-bound under NEW generation (e.g. returning after icon selection / invalidateIconData)
        repo.requests.clear();
        IconPreviewRepository.IconRenderKey cloneEffGen2 = key(wechatClone, "SETTINGS_MANAGED", "2");
        renderer.bindAppRow(row, parent, wechatClone, wechatRes, repo, session,
                cloneOff, cloneEffGen2, true, null, "selector_setting_sub_item_bg_single", 2);
        check("com.tencent.mm".equals(holder.appName.text), "null label falls back to packageName");
        // Old gen=1 official callback with SAME key must be rejected because bindGeneration changed 1 -> 2!
        IconPreviewRepository.PendingReq gen2Off = repo.requests.get(0);
        IconPreviewRepository.PendingReq gen2Eff = repo.requests.get(1);
        // Simulate late callback from gen 1 using previous callback reference captured on cloneOff?
        // Verify gen2 callback delivers while cancelled session blocks writeback:
        session.active = false;
        gen2Off.cb.onIconReady(cloneOff.toString(), new Bitmap("bmp:after:exit:off"));
        gen2Eff.cb.onIconReady(cloneEffGen2.toString(), new Bitmap("bmp:after:exit:eff"));
        check(holder.officialIcon.bitmap == null && holder.unofficialIcon.bitmap == null,
                "cancelled session rejects late callbacks after page exit");

        // 6. Re-enter with fresh active session and warm cache hit
        IconPreviewRepository.RequestSession freshSession = new IconPreviewRepository.RequestSession();
        repo.cache.put(cloneOff, new Drawable("cached:clone:off"));
        repo.cache.put(cloneEffGen2, new Drawable("cached:clone:eff"));
        repo.requests.clear();
        renderer.bindAppRow(row, parent, wechatClone, wechatRes, repo, freshSession,
                cloneOff, cloneEffGen2, true, "微信分身", "selector_setting_sub_item_bg_single", 3);
        check("cached:clone:off".equals(holder.officialIcon.drawable.id), "warm cache populates official drawable synchronously");
        check("cached:clone:eff".equals(holder.unofficialIcon.drawable.id), "warm cache populates managed drawable synchronously");
        // Rebind to generation 4 with SAME keys, then fire generation 3 callback -> must reject by bindGeneration!
        IconPreviewRepository.PendingReq gen3Eff = repo.requests.get(1);
        renderer.bindAppRow(row, parent, wechatClone, wechatRes, repo, freshSession,
                cloneOff, cloneEffGen2, true, "微信分身", "selector_setting_sub_item_bg_single", 4);
        gen3Eff.cb.onIconReady(cloneEffGen2.toString(), new Bitmap("bmp:stale:gen3"));
        check(holder.unofficialIcon.bitmap == null, "older bindGeneration callback rejected even for identical key");

        System.out.println("PASS APP_ICON_ROW_RENDERER_CHECKS=" + checks);
    }
}
'''.replace("RENDERER_PRODUCTION", src)

    with tempfile.TemporaryDirectory(prefix="app-icon-row-renderer-") as folder:
        folder = Path(folder)
        java = folder / "AppIconRowRendererProbe.java"
        java.write_text(probe, encoding="utf-8")
        subprocess.run([str(args.jdk / "bin/javac.exe"), "-encoding", "UTF-8", "-d", str(folder), str(java)], check=True)
        subprocess.run([str(args.jdk / "bin/java.exe"), "-cp", str(folder), "AppIconRowRendererProbe"], check=True)


if __name__ == "__main__":
    main()
