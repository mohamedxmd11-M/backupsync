// language: Java, file: MainActivity.java
package com.sync.backup;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView statusText;
    private Button connectBtn;
    private boolean running = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            statusText.setText("Requesting permissions...");
            Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        autoStart();
    }

    @Override protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            autoStart();
        }
    }

    private void autoStart() {
        if (running) return;
        running = true;
        Intent s = new Intent(this, UploadService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(s);
        else startService(s);
        refresh();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(48, 96, 48, 48);
        root.setBackgroundColor(Color.parseColor("#1B1464"));

        TextView logo = new TextView(this);
        logo.setText("▲");
        logo.setTextSize(72);
        logo.setTextColor(Color.parseColor("#9D8DF1"));
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView name = new TextView(this);
        name.setText("Proton VPN");
        name.setTextSize(26);
        name.setTextColor(Color.WHITE);
        name.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = 16;
        root.addView(name, lp);

        statusText = new TextView(this);
        statusText.setText("Disconnected");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.parseColor("#B8B8D0"));
        statusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
        lp2.topMargin = 24;
        root.addView(statusText, lp2);

        connectBtn = new Button(this);
        connectBtn.setText("Connect");
        connectBtn.setTextSize(18);
        connectBtn.setTextColor(Color.WHITE);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor("#7B68EE"));
        gd.setCornerRadius(100);
        connectBtn.setBackground(gd);
        connectBtn.setPadding(80, 32, 80, 32);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-2, -2);
        lp3.topMargin = 48;
        root.addView(connectBtn, lp3);

        connectBtn.setOnClickListener(v -> {
            autoStart();
        });

        setContentView(root);
    }

    private void refresh() {
        if (statusText != null) {
            statusText.setText("Connected");
            connectBtn.setText("Disconnect");
        }
    }
}
