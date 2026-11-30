package com.arena.loudalarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarm hilang saat HP restart. Pasang ulang otomatis. */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Prefs.enabled(context)) {
            AlarmScheduler.schedule(context);
        }
    }
}
