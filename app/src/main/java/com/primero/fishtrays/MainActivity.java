package com.primero.fishtrays;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;

import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;

/**
 * Opens the live orders app in a Chrome Custom Tab. Custom Tabs run inside the
 * phone's real Chrome, so Claude / Google sign-in works and the login is shared
 * with Chrome. When the user closes the tab, this activity closes too.
 */
public class MainActivity extends Activity {
    private static final String APP_URL = "https://claude.ai/artifact/AWZjhsmG6nJ1ADwqQvhK3h";
    private boolean launched = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) launched = state.getBoolean("launched", false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (launched) {
            // Returned from the tab (user closed it): leave the app
            finish();
            return;
        }
        launched = true;
        openApp();
    }

    private void openApp() {
        int brand = Color.parseColor("#B94045");
        CustomTabsIntent tab = new CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(new CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(brand)
                        .setNavigationBarColor(Color.WHITE)
                        .build())
                .setShowTitle(true)
                .setUrlBarHidingEnabled(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                .build();
        Uri uri = Uri.parse(APP_URL);
        try {
            tab.intent.setPackage("com.android.chrome");
            tab.launchUrl(this, uri);
        } catch (Exception noChrome) {
            try {
                tab.intent.setPackage(null);
                tab.launchUrl(this, uri);
            } catch (Exception e) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("launched", launched);
    }
}
