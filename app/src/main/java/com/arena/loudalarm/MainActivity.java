package com.arena.loudalarm;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.SwitchMaterial;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private int curHour;
    private int curMinute;

    private TextView timeDisplay;
    private LinearLayout daysRow;
    private TextView statusText;
    private SwitchMaterial masterSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        curHour = Prefs.hour(this);
        curMinute = Prefs.minute(this);

        timeDisplay = findViewById(R.id.timeDisplay);
        daysRow = findViewById(R.id.daysRow);
        statusText = findViewById(R.id.statusText);
        masterSwitch = findViewById(R.id.masterSwitch);

        updateTimeDisplay();
        timeDisplay.setOnClickListener(v -> showTimePicker());
        findViewById(R.id.editTimeButton).setOnClickListener(v -> showTimePicker());

        renderDays();

        masterSwitch.setChecked(Prefs.enabled(this));
        masterSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.setTime(this, curHour, curMinute);
            Prefs.setEnabled(this, checked);
            AlarmScheduler.schedule(this);
            refreshStatus();
            if (checked) ensurePermissions();
        });

        findViewById(R.id.testButton).setOnClickListener(v -> {
            Prefs.setTime(this, curHour, curMinute);
            Intent svc = new Intent(this, AlarmService.class)
                    .setAction(AlarmService.ACTION_START);
            ContextCompat.startForegroundService(this, svc);
        });

        findViewById(R.id.fixButton).setOnClickListener(v -> openPermissionSettings());

        refreshStatus();
        ensurePermissions();
    }

    /** Dialog pemilih jam modern (Material). */
    private void showTimePicker() {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(curHour)
                .setMinute(curMinute)
                .setTitleText(getString(R.string.ui_pick_time))
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            curHour = picker.getHour();
            curMinute = picker.getMinute();
            Prefs.setTime(this, curHour, curMinute);
            updateTimeDisplay();
            if (Prefs.enabled(this)) AlarmScheduler.schedule(this);
            refreshStatus();
        });
        picker.show(getSupportFragmentManager(), "timePicker");
    }

    private void updateTimeDisplay() {
        timeDisplay.setText(String.format(Locale.getDefault(), "%02d:%02d", curHour, curMinute));
    }

    private void renderDays() {
        daysRow.removeAllViews();
        for (int i = 0; i < 7; i++) {
            final int idx = i;
            MaterialButton b = new MaterialButton(this);
            b.setText(Prefs.dayLabel(i));
            b.setTextSize(12f);
            b.setAllCaps(false);
            b.setCornerRadius(dp(14));
            b.setStrokeWidth(0);
            b.setElevation(0f);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            styleDay(b, Prefs.isDayOn(this, idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                Prefs.toggleDay(this, idx);
                styleDay(b, Prefs.isDayOn(this, idx));
                reScheduleIfEnabled();
            });
            daysRow.addView(b);
        }
    }

    private void styleDay(MaterialButton b, boolean on) {
        b.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, on ? R.color.day_on_bg : R.color.day_off_bg)));
        b.setTextColor(ContextCompat.getColor(this, on ? R.color.day_on_text : R.color.day_off_text));
    }

    private void reScheduleIfEnabled() {
        Prefs.setTime(this, curHour, curMinute);
        if (Prefs.enabled(this)) AlarmScheduler.schedule(this);
        refreshStatus();
    }

    private void refreshStatus() {
        if (!Prefs.enabled(this)) {
            statusText.setText("Alarm sedang nonaktif.\nNyalakan saklar di atas untuk mulai.");
            return;
        }
        Calendar t = AlarmScheduler.nextTrigger(this);
        long mins = Math.max(0, (t.getTimeInMillis() - System.currentTimeMillis()) / 60000L);
        String kapan = String.format(Locale.getDefault(),
                "%02d:%02d", Prefs.hour(this), Prefs.minute(this));
        statusText.setText(String.format(Locale.getDefault(),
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
        Prefs.setTime(this, curHour, curMinute);
        if (Prefs.enabled(this)) AlarmScheduler.schedule(this);
        refreshStatus();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
