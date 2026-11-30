package com.arena.loudalarm;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

/** Layar yang muncul di atas lockscreen saat alarm berbunyi. */
public class AlarmActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Tampil walau layar terkunci, dan bangunkan layar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                  | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                  | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_alarm);

        TextView tv = findViewById(R.id.alarmTime);
        tv.setText(String.format("%02d:%02d", Prefs.hour(this), Prefs.minute(this)));

        Button stop = findViewById(R.id.stopButton);
        stop.setOnClickListener(v -> {
            startService(new Intent(this, AlarmService.class)
                    .setAction(AlarmService.ACTION_STOP));
            finish();
        });
    }

    /** Tombol Back tidak boleh menutup alarm — harus ditekan tombolnya. */
    @Override
    public void onBackPressed() { /* sengaja dikosongkan */ }
}
