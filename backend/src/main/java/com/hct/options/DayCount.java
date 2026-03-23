package com.hct.options;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DayCount {
    /** ACT/365 Fixed year fraction between a and b. */
    public static double act365f(LocalDate a, LocalDate b) {
        long days = ChronoUnit.DAYS.between(a, b);
        return days / 365.0;
    }
}
