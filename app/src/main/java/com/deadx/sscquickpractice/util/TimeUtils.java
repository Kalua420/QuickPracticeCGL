package com.deadx.sscquickpractice.util;

import java.util.Locale;

public final class TimeUtils {

    private TimeUtils() {
    }

    public static String clock(int totalSeconds) {
        int safe = Math.max(0, totalSeconds);
        return String.format(Locale.ROOT, "%02d:%02d", safe / 60, safe % 60);
    }

    public static String duration(long totalSeconds) {
        long safe = Math.max(0, totalSeconds);
        long minutes = safe / 60;
        long seconds = safe % 60;
        if (minutes <= 0) {
            return seconds + "s";
        }
        return minutes + "m " + seconds + "s";
    }
}
