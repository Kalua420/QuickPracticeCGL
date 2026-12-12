package com.deadx.sscquickpractice.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtils {

    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateUtils() {
    }

    public static String today() {
        return LocalDate.now().format(ISO);
    }

    public static LocalDate[] last7Days() {
        LocalDate today = LocalDate.now();
        LocalDate[] days = new LocalDate[7];
        for (int i = 0; i < 7; i++) {
            days[i] = today.minusDays(6 - i);
        }
        return days;
    }

    public static String shortDay(LocalDate date) {
        return date.getDayOfWeek().name().substring(0, 1);
    }
}
