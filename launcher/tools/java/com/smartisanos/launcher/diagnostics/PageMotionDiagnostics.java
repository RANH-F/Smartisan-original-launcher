package com.smartisanos.launcher.diagnostics;

import android.os.Build;
import android.os.Trace;
import android.util.Log;

public final class PageMotionDiagnostics {
    private static final String TAG = "LauncherPageMotion";

    private PageMotionDiagnostics() {}

    public static void recordPosition(float positionX, int pageIndex, int workspaceMode) {
        if (Build.VERSION.SDK_INT >= 29) {
            Api29.recordPosition(positionX, pageIndex, workspaceMode);
        }
    }

    public static void recordScrollProgress(float page, boolean settling) {
        if (Build.VERSION.SDK_INT >= 29) {
            Api29.recordScrollProgress(page, settling);
        }
    }

    public static void recordQuickDesktopPage(int pageIndex) {
        if (Build.VERSION.SDK_INT >= 29) {
            Api29.recordQuickDesktopPage(pageIndex);
        }
    }

    private static class Api29 {
        static void recordPosition(float positionX, int pageIndex, int workspaceMode) {
            if (!enabled()) {
                return;
            }
            Trace.setCounter("LauncherWorkspaceX100", Math.round(positionX * 100.0f));
            Trace.setCounter("LauncherPageIndex", pageIndex);
            Trace.setCounter("LauncherPageMode", workspaceMode);
        }

        static void recordScrollProgress(float page, boolean settling) {
            if (enabled()) {
                Trace.setCounter(settling ? "LauncherPageSettle10000" : "LauncherPageDrag10000",
                        Math.round(page * 10000.0f));
            }
        }

        static void recordQuickDesktopPage(int pageIndex) {
            if (enabled()) {
                Trace.setCounter("LauncherQuickDesktopPage", pageIndex);
            }
        }

        private static boolean enabled() {
            return Trace.isEnabled() && Log.isLoggable(TAG, Log.DEBUG);
        }
    }
}
