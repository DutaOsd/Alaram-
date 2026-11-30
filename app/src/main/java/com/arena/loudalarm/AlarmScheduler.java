package com.arena.loudalarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;

/**
 * Penjadwal alarm.
 *
 * Kunci ketepatan waktu:
 *  1. setAlarmClock()  -> paling diprioritaskan sistem, jam tampil di status bar,
 *                         tidak terkena Doze / App Standby.
 *  2. setExactAndAllowWhileIdle() -> cadangan bila batas kuota setAlarmClock tercapai.
 *  3. AlarmManager.RTC_WAKEUP -> membangunkan perangkat dari tidur.
 */
public final class AlarmScheduler {

    private static final String TAG = "AlarmScheduler";
    public static final int REQ_CODE = 1001;

    public static void schedule(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        cancel(ctx);
        if (!Prefs.enabled(ctx)) {
            Log.d(TAG, "Alarm nonaktif, tidak dijadwalkan.");
            return;
        }

        Calendar next = nextTrigger(ctx);
        PendingIntent pi = alarmIntent(ctx);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                // Tampil sebagai jam alarm di status bar + kebal Doze.
                PendingIntent show = PendingIntent.getActivity(
                        ctx, REQ_CODE + 1, new Intent(ctx, MainActivity.class),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(next.getTimeInMillis(), show), pi);
                Log.d(TAG, "setAlarmClock -> " + next.getTime());
                return;
            }
        } catch (SecurityException e) {
            Log.w(TAG, "setAlarmClock ditolak: " + e.getMessage());
        }

        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
            Log.d(TAG, "setExactAndAllowWhileIdle -> " + next.getTime());
        } catch (SecurityException e) {
            // Izin SCHEDULE_EXACT_ALARM dicabut pada Android 12+ untuk sebagian aplikasi.
            Log.e(TAG, "Izin alarm tepat waktu tidak ada, memakai alarm tidak tepat.", e);
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        }
    }

    public static void cancel(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarmIntent(ctx));
    }

    /** Hitung waktu dering berikutnya sesuai hari yang dipilih. */
    public static Calendar nextTrigger(Context ctx) {
        Calendar now = Calendar.getInstance();
        Calendar t = (Calendar) now.clone();
        t.set(Calendar.HOUR_OF_DAY, Prefs.hour(ctx));
        t.set(Calendar.MINUTE, Prefs.minute(ctx));
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        if (!t.after(now)) t.add(Calendar.DAY_OF_YEAR, 1);

        // Geser maju sampai menemukan hari yang dicentang (maks 7 hari).
        for (int i = 0; i < 8; i++) {
            int idx = (t.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Senin=0 ... Minggu=6
            if (Prefs.isDayOn(ctx, idx)) break;
            t.add(Calendar.DAY_OF_YEAR, 1);
        }
        return t;
    }

    private static PendingIntent alarmIntent(Context ctx) {
        Intent i = new Intent(ctx, AlarmReceiver.class);
        i.setAction(AlarmReceiver.ACTION_FIRE);
        return PendingIntent.getBroadcast(ctx, REQ_CODE, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private AlarmScheduler() {}
}
