package com.arena.loudalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

/**
 * Inti "dering semaksimal mungkin".
 *
 * Strategi:
 *  1. STREAM_ALARM dipaksa ke volume maksimum (melewati mode getar/senyap).
 *  2. Nada alarm bawaan + getar berulang sebagai lapisan kedua.
 *  3. WakeLock + WifiLock agar CPU tidak tidur di tengah dering.
 *  4. Sebagai layanan foreground, proses tidak dimatikan sistem.
 *
 * Catatan penting: STREAM_ALARM TIDAK dibisukan oleh mode Senyap/Getar.
 * Yang benar-benar bisa membisukannya hanya mode Jangan Ganggu (DND) dengan
 * pengecualian alarm dimatikan — itu urusan setelan sistem, bukan aplikasi.
 */
public class AlarmService extends Service {

    public static final String ACTION_START = "com.arena.loudalarm.START";
    public static final String ACTION_STOP  = "com.arena.loudalarm.STOP";

    private static final String CH_ID = "alarm_max";
    private static final int NOTIF_ID = 42;

    private MediaPlayer player;
    private Vibrator vibrator;
    private PowerManager.WakeLock wakeLock;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable reRinger;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopEverything();
            return START_NOT_STICKY;
        }

        startForeground(NOTIF_ID, buildNotification());
        acquireLocks();
        forceMaxAlarmVolume();
        playLoud();
        vibrateLoop();
        return START_STICKY; // kalau dibunuh sistem, hidupkan ulang
    }

    // ------------------------------------------------------------------ audio
    private void forceMaxAlarmVolume() {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return;
        try {
            int max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            am.setStreamVolume(AudioManager.STREAM_ALARM, max, 0);
            Log.d("AlarmService", "Volume STREAM_ALARM dipaksa ke " + max);
        } catch (SecurityException e) {
            Log.w("AlarmService", "Tidak boleh mengubah volume: " + e.getMessage());
        }
        // Jangan sentuh STREAM_RING — pengguna mungkin sengaja mengecilkannya.
    }

    private void playLoud() {
        stopPlayer();

        Uri uri = null;
        try {
            uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.alarm_loud);
        } catch (Exception e) {
            Log.w("AlarmService", "Nada kustom tidak ditemukan, pakai nada bawaan.");
        }
        if (uri == null) {
            uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        }
        if (uri == null) {
            uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        }

        player = new MediaPlayer();
        try {
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)          // <- kunci utama
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            player.setDataSource(this, uri);
            player.setLooping(true);
            player.setVolume(1.0f, 1.0f);
            player.prepare();
            player.start();
            Log.d("AlarmService", "Dering dimulai: " + uri);
        } catch (Exception e) {
            Log.e("AlarmService", "Gagal memutar nada, coba nada bawaan.", e);
            stopPlayer();
            try {
                player = MediaPlayer.create(this, RingtoneManager.getDefaultUri(
                        RingtoneManager.TYPE_ALARM));
                if (player != null) {
                    player.setLooping(true);
                    player.start();
                }
            } catch (Exception e2) {
                Log.e("AlarmService", "Nada cadangan juga gagal.", e2);
            }
        }

        // Lapisan ketiga: kalau MediaPlayer mati (mis. audio fokus direbut),
        // pasang ulang tiap 3 detik supaya dering tidak pernah berhenti diam-diam.
        reRinger = new Runnable() {
            @Override public void run() {
                if (player == null || !isPlayingSafe()) {
                    Log.w("AlarmService", "Dering berhenti sendiri, dipasang ulang.");
                    playLoud();
                    return;
                }
                handler.postDelayed(this, 3000);
            }
        };
        handler.postDelayed(reRinger, 3000);
    }

    private boolean isPlayingSafe() {
        try { return player != null && player.isPlaying(); }
        catch (IllegalStateException e) { return false; }
    }

    private void stopPlayer() {
        if (reRinger != null) handler.removeCallbacks(reRinger);
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.release(); } catch (Exception ignored) {}
            player = null;
        }
    }

    // ----------------------------------------------------------------- getar
    private void vibrateLoop() {
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        long[] pattern = {0, 800, 400, 800, 400, 1200, 600};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0)); // 0 = ulang terus
        } else {
            vibrator.vibrate(pattern, 0);
        }
    }

    // ------------------------------------------------------------------ kunci
    private void acquireLocks() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm == null) return;
        wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "LoudAlarm::alarm");
        wakeLock.setReferenceCounted(false);
        wakeLock.acquire(10 * 60 * 1000L); // maksimal 10 menit, jaga-jaga
    }

    // ----------------------------------------------------------- notifikasi
    private Notification buildNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            NotificationChannel ch = new NotificationChannel(
                    CH_ID, getString(R.string.channel_alarm), NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Alarm dengan prioritas maksimum");
            ch.setBypassDnd(true);                                   // <- tembus DND
            ch.setSound(null, null);                                 // suara diurus MediaPlayer
            ch.enableVibration(false);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }

        Intent full = new Intent(this, AlarmActivity.class);
        full.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, full,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new Notification.Builder(this, CH_ID)
                .setContentTitle("⏰ Alarm berbunyi")
                .setContentText("Ketuk untuk mematikan")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setCategory(Notification.CATEGORY_ALARM)
                .setPriority(Notification.PRIORITY_MAX)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(pi)
                .setFullScreenIntent(pi, true)   // munculkan layar walau HP terkunci
                .build();
    }

    // ------------------------------------------------------------------ hidup
    private void stopEverything() {
        stopPlayer();
        if (vibrator != null) vibrator.cancel();
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopPlayer();
        if (vibrator != null) vibrator.cancel();
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
