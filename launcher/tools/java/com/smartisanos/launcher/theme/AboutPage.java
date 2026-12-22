package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/** About content only. The shared host owns transitions, history and error handling. */
final class AboutPage {
    private AboutPage() {}

    static View create(final Activity activity, SettingsResourceContext context) {
        final Resources resources = context.getResources();
        View root = inflate(activity, context, "setting_about_us");
        View aboutLogo = find(resources, root, "about_logo_image");
        AboutReadOnlyCards.bind(resources, root, aboutLogo, isSettingsDarkMode(activity));
        bindBackTitle(activity, resources, root, "view_title",
                getString(resources, "setting_about_us", "关于我们"), "ABOUT", backToMainAction(activity));
        hide(resources, root, "setting_more_product");
        click(activity, resources, root, "setting_follow_weixin", new View.OnClickListener() {
            public void onClick(View view) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse(getString(resources, "author_bilibili_url", "")));
                    intent.addCategory(Intent.CATEGORY_BROWSABLE);
                    activity.startActivity(intent);
                } catch (android.content.ActivityNotFoundException | SecurityException error) {
                    SmartisanToast.show(activity, getString(resources, "author_homepage_open_failed", ""),
                            Toast.LENGTH_SHORT);
                }
            }
        });
        click(activity, resources, root, "setting_developer_support", new View.OnClickListener() {
            public void onClick(View view) { DeveloperSupportPage.show(activity); }
        });
        return root;
    }
}
