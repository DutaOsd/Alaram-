package com.arena.loudalarm;

import android.content.Context;
import android.content.SharedPreferences;

/** Penyimpanan sederhana: jam, menit, hari aktif, dan status aktif alarm. */
public final class Prefs {

    public static final int[] DAY_LABELS = {
            android.R.string.ok, 0, 0, 0, 0, 0, 0, 0 // placeholder, lihat dayLabel()
    };

    private static SharedPreferences sp(Context ctx) {
        return ctx.getSharedPreferences("loudalarm", Context.MODE_PRIVATE);
    }

    public static int hour(Context c)   { return sp(c).getInt("hour", 6); }
    public static int minute(Context c) { return sp(c).getInt("minute", 30); }

    public static void setTime(Context c, int h, int m) {
        sp(c).edit().putInt("hour", h).putInt("minute", m).apply();
    }

    public static boolean enabled(Context c) { return sp(c).getBoolean("enabled", false); }
    public static void setEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean("enabled", v).apply();
    }

    /** Bitmask hari: bit 0 = Senin ... bit 6 = Minggu. */
    public static int days(Context c) { return sp(c).getInt("days", 0b1111111); }

    public static void setDays(Context c, int mask) {
        sp(c).edit().putInt("days", mask).apply();
    }

    public static boolean isDayOn(Context c, int idx) {
        return (days(c) & (1 << idx)) != 0;
    }

    public static void toggleDay(Context c, int idx) {
        setDays(c, days(c) ^ (1 << idx));
    }

    /** Label 2 huruf: Sen Sel Rab Kam Jum Sab Min */
    public static String dayLabel(int idx) {
        switch (idx) {
            case 0: return "Sen";
            case 1: return "Sel";
            case 2: return "Rab";
            case 3: return "Kam";
            case 4: return "Jum";
            case 5: return "Sab";
            default: return "Min";
        }
    }

    /** Menit-menit dari sekarang sampai jadwal berikutnya (real time). */
    public static long minutesUntilNext(Context c) {
        java.util.Calendar now = java.util.Calendar.getInstance();
        java.util.Calendar t = (java.util.Calendar) now.clone();
        t.set(java.util.Calendar.HOUR_OF_DAY, hour(c));
        t.set(java.util.Calendar.MINUTE, minute(c));
        t.set(java.util.Calendar.SECOND, 0);
        t.set(java.util.Calendar.MILLISECOND, 0);
        if (!t.after(now)) t.add(java.util.Calendar.DAY_OF_YEAR, 1);
        return Math.max(0, (t.getTimeInMillis() - now.getTimeInMillis()) / 60000L);
    }

    private Prefs() {}
}
