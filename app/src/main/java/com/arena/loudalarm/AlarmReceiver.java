package com.arena.loudalarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

/**
 * Dipanggil AlarmManager tepat pada waktunya.
 * Tugasnya hanya satu: secepat mungkin menyalakan AlarmService.
 * Jangan menaruh pekerjaan berat di sini — receiver punya batas ~10 detik.
 */
public class AlarmReceiver extends BroadcastReceiver {

    public static final String ACTION_FIRE = "com.arena.loudalarm.FIRE";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("AlarmReceiver", "Alarm berbunyi! action=" + intent.getAction());

        Intent svc = new Intent(context, AlarmService.class);
        svc.setAction(AlarmService.ACTION_START);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(svc);
        } else {
            context.startService(svc);
        }

        // Jadwalkan ulang untuk hari berikutnya.
        AlarmScheduler.schedule(context);
    }
}
