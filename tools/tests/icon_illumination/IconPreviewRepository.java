/** Controlled queue for isolated projection tests only. */
package com.smartisanos.home.settings.icons;
public final class IconPreviewRepository {
    public static Runnable queued;
    public static IconPreviewRepository get(android.content.Context context) {
        return new IconPreviewRepository();
    }
    public boolean scheduleProjectionRecovery(Runnable work) { return false; }
    public void schedulePersistence(Runnable work) { queued = work; }
}
