package com.hct.options;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ValuationTime(LocalDateTime valuationDateTime) {

    public ValuationTime {
        if (valuationDateTime == null) {
            throw new IllegalArgumentException("valuationDateTime is required");
        }
    }

    /** current time (system default zone assumed configured at app start) */
    public static ValuationTime now() {
        return new ValuationTime(LocalDateTime.now());
    }

    /** explicit timestamp */
    public static ValuationTime on(LocalDateTime dateTime) {
        return new ValuationTime(dateTime);
    }

    /** 9:30 AM (market open) */
    public static ValuationTime open(LocalDate date) {
        return new ValuationTime(date.atTime(9, 30));
    }

    /** 4:00 PM (market close) */
    public static ValuationTime close(LocalDate date) {
        return new ValuationTime(date.atTime(16, 0));
    }
}
