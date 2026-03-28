package com.hct.options;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DayCount {
    /** ACT/365 Fixed year fraction between a and b. */
    public static double act365f(LocalDate a, LocalDate b) {
        long days = ChronoUnit.DAYS.between(a, b);
        return days / 365.0;
    }

    /** ACT/365 Fixed year fraction between two LocalDateTimes (same system zone assumed). */
    public static double act365f(LocalDateTime a, LocalDateTime b) {
        long seconds = ChronoUnit.SECONDS.between(a, b);
        return seconds / (365.0 * 24.0 * 60.0 * 60.0);
    }
}
