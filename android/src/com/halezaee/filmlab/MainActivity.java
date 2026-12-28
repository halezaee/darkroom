package com.halezaee.filmlab;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQ_PICK = 1001, REQ_PERM = 1002;
    static final String BASE = "file:///android_asset/index.html";
    private Uri cameraUri;
    private ValueCallback<Uri[]> fileCallback;
    private WebView web;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow(); w.setStatusBarColor(0xFF000000); w.setNavigationBarColor(0xFF000000);
        web = new WebView(this); web.setBackgroundColor(0xFF000000); web.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true); s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true); s.setAllowUniversalAccessFromFileURLs(true);
        s.setMediaPlaybackRequiresUserGesture(false); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false); s.setBuiltInZoomControls(false);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new Client());
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb; openPicker(p != null && p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE); return true;
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            if (url == null) return;
            if (url.startsWith("data:")) toast(saveDataUrl(url, null) ? "Saved to Pictures/Dark Room" : "Save failed");
            else if (url.startsWith("blob:")) web.evaluateJavascript("(function(){fetch('" + url.replace("'", "\\'")
                + "').then(function(r){return r.blob();}).then(function(b){var fr=new FileReader();fr.onload=function(){Android.saveImage(fr.result,'');};fr.readAsDataURL(b);});})();", null);
        });
        if (Build.VERSION.SDK_INT <= 28 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0)
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, REQ_PERM);
        loadPage();                                       // the page restores its own autosaved session
        new Thread(() -> {                                  // updates: page for next launch, APK offer now
            WebUpdate.check(getApplicationContext());
            AppUpdate.check(MainActivity.this);
        }).start();
    }

    /** If Android kills the page's renderer (usually low memory while editing big photos), rebuild the
        WebView instead of letting the whole app close; the page then restores its autosaved session. */
    private class Client extends WebViewClient {
        @Override public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) {
            if (v != web) return true;
            android.view.ViewGroup parent = (android.view.ViewGroup) v.getParent();
            if (parent != null) parent.removeView(v);
            v.destroy(); web = null;
            recreate();
            return true;
        }
    }

    /** Newest usable page: the one downloaded from GitHub when it is newer, else the bundled one.
        Loaded with the bundled page's address so drafts and presets (same origin) are kept. */
    private void loadPage() {
        byte[] p = WebUpdate.newer(this);
        if (p == null) { web.loadUrl(BASE); return; }
        try { web.loadDataWithBaseURL(BASE, new String(p, "UTF-8"), "text/html", "UTF-8", null); }
        catch (Throwable t) { web.loadUrl(BASE); }
    }

    private void openPicker(boolean multi) {
        Intent get = new Intent(Intent.ACTION_GET_CONTENT); get.addCategory(Intent.CATEGORY_OPENABLE); get.setType("image/*");
        if (multi) get.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        Intent chooser = Intent.createChooser(get, multi ? "Choose up to 9 photos" : "Choose a photo");
        cameraUri = null;
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, "DarkRoom_cam_" + stamp() + ".jpg");
                v.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Dark Room");
                cameraUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (cameraUri != null) {
                    Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE); cam.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
                    cam.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (cam.resolveActivity(getPackageManager()) != null) chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
                    else deleteCameraUri();
                }
            } catch (Exception e) { cameraUri = null; }
        }
        try { startActivityForResult(chooser, REQ_PICK); }
        catch (Exception e) {
            deleteCameraUri();
            if (fileCallback != null) { fileCallback.onReceiveValue(null); fileCallback = null; }
            toast("No photo picker available");
        }
    }

    private void deleteCameraUri() {
        if (cameraUri != null) { try { getContentResolver().delete(cameraUri, null, null); } catch (Exception e) { } cameraUri = null; }
    }

    private boolean cameraUriHasData() {
        if (cameraUri == null) return false;
        try (InputStream in = getContentResolver().openInputStream(cameraUri)) { return in != null && in.read() != -1; }
        catch (Exception e) { return false; }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req != REQ_PICK) { super.onActivityResult(req, res, data); return; }
        Uri[] out = null;
        if (res == RESULT_OK) {
            ClipData clip = data != null ? data.getClipData() : null;
            if (clip != null && clip.getItemCount() > 0) {
                ArrayList<Uri> l = new ArrayList<>();
                for (int i = 0; i < clip.getItemCount(); i++) { Uri u = clip.getItemAt(i).getUri(); if (u != null) l.add(u); }
                if (l.isEmpty() && data.getData() != null) l.add(data.getData());
                out = l.isEmpty() ? null : l.toArray(new Uri[0]); deleteCameraUri();
            } else if (data != null && data.getData() != null) { out = new Uri[]{data.getData()}; deleteCameraUri(); }
            else if (cameraUriHasData()) { out = new Uri[]{cameraUri}; cameraUri = null; }
            else deleteCameraUri();
        } else deleteCameraUri();
        if (fileCallback != null) { fileCallback.onReceiveValue(out); fileCallback = null; }
    }

    private static String stamp() { return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()); }

    void toast(final String m) { runOnUiThread(() -> Toast.makeText(MainActivity.this, m, Toast.LENGTH_SHORT).show()); }

    boolean saveDataUrl(String data, String name) {
        try {
            int comma = data.indexOf(',');
            if (data.startsWith("data:") && comma > 0) data = data.substring(comma + 1);
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            if (name == null || name.trim().isEmpty()) name = "DarkRoom_" + stamp() + ".jpg";
            name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
            String lc = name.toLowerCase(Locale.US);
            if (!lc.endsWith(".jpg") && !lc.endsWith(".jpeg")) name += ".jpg";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = getContentResolver(); ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name); v.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Dark Room");
                v.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri u = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (u == null) return false;
                try (OutputStream o = cr.openOutputStream(u)) { if (o == null) return false; o.write(bytes); }
                v.clear(); v.put(MediaStore.MediaColumns.IS_PENDING, 0); cr.update(u, v, null, null);
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Dark Room");
                if (!dir.exists() && !dir.mkdirs()) return false;
                File f = new File(dir, name);
                try (FileOutputStream o = new FileOutputStream(f)) { o.write(bytes); }
                MediaScannerConnection.scanFile(this, new String[]{f.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
            }
            return true;
        } catch (Throwable t) { return false; }
    }

    public class Bridge {
        @JavascriptInterface public boolean saveImage(String data, String name) {
            boolean ok = saveDataUrl(data, name); if (!ok) toast("Save failed"); return ok;
        }
        @JavascriptInterface public boolean saveImage(String data) { return saveImage(data, null); }
        @JavascriptInterface public String appVersion() {
            try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Throwable t) { return ""; }
        }
    }

    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else finish(); }

    @Override protected void onDestroy() { if (web != null) { web.destroy(); web = null; } super.onDestroy(); }
}
