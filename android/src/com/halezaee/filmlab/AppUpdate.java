package com.halezaee.filmlab;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

/** APK updates: version.json in Hale's GitHub repo names the newest APK; when it is newer than this one, offer to download it. */
final class AppUpdate {
    static final String URL_INFO = "https://raw.githubusercontent.com/halezaee/darkroom/main/version.json";
    private AppUpdate() { }

    static void check(final Activity a) {
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(URL_INFO + "?t=" + System.currentTimeMillis()).openConnection();
            h.setConnectTimeout(8000); h.setReadTimeout(15000); h.setUseCaches(false);
            if (h.getResponseCode() != 200) return;
            final JSONObject j = new JSONObject(new String(WebUpdate.read(h.getInputStream()), "UTF-8"));
            long mine = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionCode;
            final long code = j.optLong("code", 0);
            if (code <= mine) return;
            final String later = "skip-" + code;
            if (a.getSharedPreferences("upd", 0).getLong(later, 0) > System.currentTimeMillis()) return;
            a.runOnUiThread(new Runnable() { public void run() {
                if (a.isFinishing()) return;
                String notes = j.optString("notes", "");
                new AlertDialog.Builder(a, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle("Dark Room " + j.optString("name", "") + " is available")
                    .setMessage(notes.isEmpty() ? "A new version is ready to download." : notes)
                    .setNegativeButton("Later", (d, w) -> a.getSharedPreferences("upd", 0).edit()
                        .putLong(later, System.currentTimeMillis() + 2L * 86400000L).apply())
                    .setPositiveButton("Download", (d, w) -> {
                        try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(j.optString("url")))); } catch (Throwable t) { }
                    })
                    .show();
            }});
        } catch (Throwable t) {
        } finally { if (h != null) h.disconnect(); }
    }
}
