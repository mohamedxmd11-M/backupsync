// language: Java, file: MainActivity.java
package com.sync.backup;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.TextView;

public class MainActivity extends Activity {
    TextView status;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        status = new TextView(this);
        status.setPadding(40, 80, 40, 40);
        status.setTextSize(16);
        setContentView(status);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            status.setText("جاري طلب الصلاحية...");
            Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        startUpload();
    }

    @Override protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            startUpload();
        }
    }

    private void startUpload() {
        try {
            Intent s = new Intent(this, UploadService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(s);
            else startService(s);
            status.setText("الخدمة اشتغلت. جاري الرفع...");
            startStatusWatcher();
        } catch (Exception e) {
            status.setText("خطأ: " + e.getMessage());
        }
    }

    private void startStatusWatcher() {
        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("backupsync", MODE_PRIVATE);
            String s = prefs.getString("status", "لا يوجد حالة");
            status.setText("الحالة: " + s);
        }, 8000);
    }
}
