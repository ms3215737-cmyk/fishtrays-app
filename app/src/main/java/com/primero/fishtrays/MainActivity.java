package com.primero.fishtrays;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

/**
 * Standalone orders app. The web app ships inside the APK (assets/www) and is
 * served from a private https origin; data is synced through Firebase.
 */
public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + HOST + "/assets/www/index.html";
    // The app's code is read from GitHub on every start, so changes arrive without installing a new APK.
    // The last good copy is kept for offline use; the copy inside the APK is the final fallback.
    private static final String REMOTE = "https://raw.githubusercontent.com/ms3215737-cmyk/fishtrays-app/standalone/app/src/main/assets/www/index.html";
    private WebView web;

    private WebResourceResponse remoteIndex() {
        File cache = new File(getFilesDir(), "index_remote.html");
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(REMOTE + "?t=" + (System.currentTimeMillis() / 60000)).openConnection();
            c.setConnectTimeout(4000);
            c.setReadTimeout(8000);
            c.setUseCaches(false);
            if (c.getResponseCode() == 200) {
                InputStream in = c.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();
                byte[] body = out.toByteArray();
                String head = new String(body, 0, Math.min(body.length, 200), "UTF-8");
                if (body.length > 50000 && head.toLowerCase().contains("<!doctype html")) {
                    try (FileOutputStream f = new FileOutputStream(cache)) { f.write(body); }
                    return new WebResourceResponse("text/html", "utf-8", new ByteArrayInputStream(body));
                }
            }
        } catch (Exception ignored) {}
        try {
            if (cache.exists()) return new WebResourceResponse("text/html", "utf-8", new ByteArrayInputStream(Files.readAllBytes(cache.toPath())));
        } catch (Exception ignored) {}
        return null;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.parseColor("#B94045"));

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .setDomain(HOST)
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#faf7f2"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost()) && "/assets/www/index.html".equals(u.getPath())) {
                    WebResourceResponse x = remoteIndex();
                    if (x != null) return x;
                }
                return loader.shouldInterceptRequest(u);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                // WhatsApp, phone and any outside link open in the right app
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception ignored) {}
                return true;
            }
        });

        if (state == null || web.restoreState(state) == null) web.loadUrl(START);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
