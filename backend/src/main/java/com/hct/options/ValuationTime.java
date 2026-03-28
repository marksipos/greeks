package com.hct.options;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public record ValuationTime(LocalDateTime valuationDateTime, ZoneId zoneId) {
    public static final ZoneId DEFAULT_ZONE = ZoneId.of("America/New_York");

    public ValuationTime {
        if (valuationDateTime == null) {
            throw new IllegalArgumentException("valuationDateTime is required");
        }
        if (zoneId == null) {
            throw new IllegalArgumentException("zoneId is required");
        }
    }

    public static ValuationTime afterClose(LocalDate valuationDate) {
        return new ValuationTime(valuationDate.atTime(16, 0), DEFAULT_ZONE);
    }

    public static ValuationTime of(LocalDateTime valuationDateTime) {
        return new ValuationTime(valuationDateTime, DEFAULT_ZONE);
    }
}
