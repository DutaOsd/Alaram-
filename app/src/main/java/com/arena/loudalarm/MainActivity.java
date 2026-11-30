package com.arena.loudalarm;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private TimePicker picker;
    private LinearLayout daysRow;
    private TextView status;
    private Switch masterSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(20));
        root.setBackgroundColor(0xFFFAFAFB);

        // --- judul
        TextView title = new TextView(this);
        title.setText("LoudAlarm");
        title.setTextSize(26f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(0xFF12161F);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Alarm yang tetap berdering keras meski HP mode senyap");
        sub.setTextSize(12.5f);
        sub.setTextColor(0xFF6B7280);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);

        // --- jam
        picker = new TimePicker(this);
        picker.setIs24HourView(true);
        picker.setHour(Prefs.hour(this));
        picker.setMinute(Prefs.minute(this));
        picker.setPadding(0, 0, 0, dp(8));
        root.addView(picker);

        // --- hari
        daysRow = new LinearLayout(this);
        daysRow.setOrientation(LinearLayout.HORIZONTAL);
        daysRow.setPadding(0, dp(8), 0, dp(14));
        root.addView(daysRow);
        renderDays();

        // --- saklar utama
        masterSwitch = new Switch(this);
        masterSwitch.setText("  Aktifkan alarm");
        masterSwitch.setTextSize(15f);
        masterSwitch.setChecked(Prefs.enabled(this));
        masterSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.setTime(this, picker.getHour(), picker.getMinute());
            Prefs.setEnabled(this, checked);
            AlarmScheduler.schedule(this);
            refreshStatus();
            if (checked) ensurePermissions();
        });
        root.addView(masterSwitch, matchWrap());

        // --- tombol tes
        Button test = new Button(this);
        test.setText("Tes dering sekarang");
        test.setAllCaps(false);
        test.setOnClickListener(v -> {
            Prefs.setTime(this, picker.getHour(), picker.getMinute());
            Intent svc = new Intent(this, AlarmService.class)
                    .setAction(AlarmService.ACTION_START);
            ContextCompat.startForegroundService(this, svc);
        });
        root.addView(test, matchWrap());

        // --- tombol izin
        Button fix = new Button(this);
        fix.setText("Buka pengaturan izin penting");
        fix.setAllCaps(false);
        fix.setOnClickListener(v -> openPermissionSettings());
        root.addView(fix, matchWrap());

        // --- teks status
        status = new TextView(this);
        status.setTextSize(12f);
        status.setTextColor(0xFF1F4E79);
        status.setPadding(0, dp(16), 0, 0);
        root.addView(status);

        setContentView(root);
        refreshStatus();
        ensurePermissions();
    }

    private void renderDays() {
        daysRow.removeAllViews();
        for (int i = 0; i < 7; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(Prefs.dayLabel(i));
            b.setTextSize(11f);
            b.setAllCaps(false);
            b.setPadding(0, 0, 0, 0);
            styleDay(b, Prefs.isDayOn(this, idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            lp.setMargins(dp(2), 0, dp(2), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                Prefs.toggleDay(this, idx);
                styleDay(b, Prefs.isDayOn(this, idx));
                reScheduleIfEnabled();
            });
            daysRow.addView(b);
        }
    }

    private void styleDay(Button b, boolean on) {
        b.setBackgroundColor(on ? 0xFFFF3B30 : 0xFFE8EBF0);
        b.setTextColor(on ? 0xFFFFFFFF : 0xFF4B5563);
    }

    private void reScheduleIfEnabled() {
        Prefs.setTime(this, picker.getHour(), picker.getMinute());
        if (Prefs.enabled(this)) AlarmScheduler.schedule(this);
        refreshStatus();
    }

    private void refreshStatus() {
        if (!Prefs.enabled(this)) {
            status.setText("Alarm sedang nonaktif.\nNyalakan saklar di atas untuk mulai.");
            return;
        }
        Calendar t = AlarmScheduler.nextTrigger(this);
        long mins = Math.max(0, (t.getTimeInMillis() - System.currentTimeMillis()) / 60000L);
        String kapan = String.format(java.util.Locale.getDefault(),
                "%02d:%02d", Prefs.hour(this), Prefs.minute(this));
        status.setText(String.format(java.util.Locale.getDefault(),
                "⏰ Berikutnya: %s hari ini\n(%d menit lagi)", kapan, mins));
    }

    // ------------------------------------------------------------- perizinan
    private void ensurePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                Toast.makeText(this,
                        "Izin \"Alarm & pengingat\" belum aktif — alarm bisa terlambat.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    /** Membuka layar-layar setelan yang menentukan alarm bisa tembus atau tidak. */
    private void openPermissionSettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            }
        } catch (Exception ignored) { }

        try {
            // Minta pengecualian dari optimasi baterai (Doze).
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }

        Toast.makeText(this,
                "Aktifkan: (1) Alarm & pengingat  (2) Baterai tanpa batas",
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Prefs.setTime(this, picker.getHour(), picker.getMinute());
        if (Prefs.enabled(this)) AlarmScheduler.schedule(this);
        refreshStatus();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }
}
