package com.ios.tvlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 16, 39);
    private final int glass = Color.argb(205, 25, 48, 91);
    private LinearLayout root, appRow, recentRow;
    private boolean panelOpen = false;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        prefs = getSharedPreferences("launcher", MODE_PRIVATE);
        buildHome();
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(26);
        d.setStroke(2, stroke); return d;
    }

    private TextView label(String s, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(18, 10, 18, 10);
        t.setFocusable(true);
        t.setBackground(shape(Color.argb(90, 65, 100, 160), Color.argb(110, 125, 180, 255)));
        return t;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void addSection(LinearLayout parent, String title) {
        TextView h = label(title, 21, true);
        h.setBackgroundColor(Color.TRANSPARENT);
        parent.addView(h, new LinearLayout.LayoutParams(-1, 54));
    }

    private void buildHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 18, 28, 18);
        root.setBackgroundColor(bg);
        setContentView(root);

        LinearLayout top = row();
        TextView brand = label("✦", 28, true);
        top.addView(brand, new LinearLayout.LayoutParams(64, 58));
        TextView home = label("⌂  HOME", 17, true);
        top.addView(home, new LinearLayout.LayoutParams(130, 58));
        TextView spacer = new TextView(this);
        top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        TextView weather = label("☁  Weather", 16, true);
        weather.setOnClickListener(v -> openWeather());
        top.addView(weather, new LinearLayout.LayoutParams(150, 58));
        TextView profile = label("●  Control Center", 16, true);
        profile.setOnClickListener(v -> showControlCenter());
        top.addView(profile, new LinearLayout.LayoutParams(205, 58));
        root.addView(top);

        TextView clock = label("Welcome Back  •  " + android.text.format.DateFormat.format("hh:mm a", System.currentTimeMillis()), 30, true);
        clock.setBackgroundColor(Color.TRANSPARENT);
        root.addView(clock, new LinearLayout.LayoutParams(-1, 76));

        TextView subtitle = label("Your entertainment, beautifully organized", 17, false);
        subtitle.setBackgroundColor(Color.TRANSPARENT);
        root.addView(subtitle);

        addSection(root, "FAVOURITE APPS  →  scroll horizontally");
        HorizontalScrollView appsScroll = new HorizontalScrollView(this);
        appsScroll.setHorizontalScrollBarEnabled(false);
        appRow = row(); appsScroll.addView(appRow);
        root.addView(appsScroll, new LinearLayout.LayoutParams(-1, 116));
        loadApps();

        addSection(root, "QUICK TOOLS");
        LinearLayout tools = row();
        addTool(tools, "Wallpaper Library", v -> showWallpaperSources());
        addTool(tools, "Recent Apps", v -> showRecentApps());
        addTool(tools, "Launcher Settings", v -> showSettings());
        root.addView(tools, new LinearLayout.LayoutParams(-1, 70));

        addSection(root, "RECENTLY USED");
        HorizontalScrollView recentScroll = new HorizontalScrollView(this);
        recentScroll.setHorizontalScrollBarEnabled(false);
        recentRow = row(); recentScroll.addView(recentRow);
        root.addView(recentScroll, new LinearLayout.LayoutParams(-1, 82));
        addRecentPlaceholder();

        TextView footer = label("iOS TV Launcher 1.0  •  Balanced Liquid Glass", 13, false);
        footer.setBackgroundColor(Color.TRANSPARENT);
        root.addView(footer);
    }

    private void addTool(LinearLayout row, String name, View.OnClickListener click) {
        TextView t = label(name, 15, true);
        t.setOnClickListener(click);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 58, 1);
        p.setMargins(5, 0, 5, 0); row.addView(t, p);
    }

    private void loadApps() {
        appRow.removeAllViews();
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
        for (android.content.pm.ResolveInfo info : apps) {
            final String pkg = info.activityInfo.packageName;
            TextView tile = label(info.loadLabel(pm).toString(), 17, true);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(shape(glass, Color.argb(180, 100, 170, 255)));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(155, 94);
            p.setMargins(6, 4, 6, 4); appRow.addView(tile, p);
            tile.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) startActivity(launch);
            });
        }
    }

    private void addRecentPlaceholder() {
        TextView t = label("Recent task access requires Usage Access permission on Android 9", 14, false);
        recentRow.addView(t, new LinearLayout.LayoutParams(-2, 62));
    }

    private void showControlCenter() {
        new AlertDialog.Builder(this)
            .setTitle("Control Center")
            .setItems(new String[]{"Wi-Fi settings", "Bluetooth settings", "TV input / display settings",
                "Ambient mode (if supported by TV)", "Light / Dark mode", "Launcher Settings", "Android Settings"},
                (d, which) -> {
                    if (which == 0) startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                    else if (which == 1) startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                    else if (which == 2 || which == 3 || which == 6) startActivity(new Intent(Settings.ACTION_SETTINGS));
                    else if (which == 4) {
                        prefs.edit().putBoolean("dark", !prefs.getBoolean("dark", true)).apply();
                        new AlertDialog.Builder(this).setMessage("Theme preference saved. Full theme switching will be added in a later build.")
                            .setPositiveButton("OK", null).show();
                    } else showSettings();
                }).show();
    }

    private void openWeather() {
        new AlertDialog.Builder(this).setTitle("Weather")
            .setMessage("Weather requires an internet weather provider and location choice. This starter build does not request location access.")
            .setPositiveButton("OK", null).show();
    }

    private void showWallpaperSources() {
        new AlertDialog.Builder(this).setTitle("Free Wallpaper Sources")
            .setItems(new String[]{"Openverse", "Wikimedia Commons"},
                (d, which) -> {
                    String url = which == 0 ? "https://openverse.org/" : "https://commons.wikimedia.org/";
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                }).show();
    }

    private void showSettings() {
        new AlertDialog.Builder(this).setTitle("Launcher Settings")
            .setItems(new String[]{"Balanced Liquid Glass (default)", "Maximum Performance",
                "Choose default Home app", "Android system settings", "Wallpaper sources"},
                (d, which) -> {
                    if (which == 0) prefs.edit().putString("mode", "balanced").apply();
                    else if (which == 1) prefs.edit().putString("mode", "performance").apply();
                    else if (which == 2) {
                        Intent i = new Intent(Settings.ACTION_SETTINGS);
                        try { startActivity(i); } catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
                    } else if (which == 3) startActivity(new Intent(Settings.ACTION_SETTINGS));
                    else showWallpaperSources();
                }).show();
    }

    private void showRecentApps() {
        try {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        } catch (Exception e) {
            new AlertDialog.Builder(this).setMessage("Android 9 restricts third-party access to other apps' tasks. Usage Access may be required.")
                .setPositiveButton("OK", null).show();
        }
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) { showControlCenter(); return true; }
        if (keyCode == KeyEvent.KEYCODE_BACK && panelOpen) { panelOpen = false; return true; }
        return super.onKeyDown(keyCode, event);
    }
}
