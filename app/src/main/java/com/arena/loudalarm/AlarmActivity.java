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

        TextView tv = new TextView(this);
        String waktu = String.format("%02d:%02d", Prefs.hour(this), Prefs.minute(this));
        tv.setText(waktu);
        tv.setTextSize(72f);
        tv.setTextColor(0xFFFFFFFF);
        tv.setGravity(android.view.Gravity.CENTER);

        Button stop = new Button(this);
        stop.setText("MATIKAN ALARM");
        stop.setTextSize(20f);
        stop.setOnClickListener(v -> {
            startService(new Intent(this, AlarmService.class)
                    .setAction(AlarmService.ACTION_STOP));
            finish();
        });

        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setGravity(android.view.Gravity.CENTER);
        root.setBackgroundColor(0xFF000000);
        root.addView(tv, new android.widget.LinearLayout.LayoutParams(-1, 0, 2f));
        root.addView(stop, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    /** Tombol Back tidak boleh menutup alarm — harus ditekan tombolnya. */
    @Override
    public void onBackPressed() { /* sengaja dikosongkan */ }
}
