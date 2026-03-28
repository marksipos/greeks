package com.hct.options;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public record ExpirationSpec(LocalDateTime expirationDateTime, ZoneId zoneId) {
    public static final ZoneId DEFAULT_ZONE = ZoneId.of("America/New_York");

    public ExpirationSpec {
        if (expirationDateTime == null) {
            throw new IllegalArgumentException("expirationDateTime is required");
        }
        if (zoneId == null) {
            throw new IllegalArgumentException("zoneId is required");
        }
    }

    public static ExpirationSpec standardEquityClose(LocalDate expiryDate) {
        return new ExpirationSpec(expiryDate.atTime(16, 0), DEFAULT_ZONE);
    }

    public static ExpirationSpec of(LocalDateTime expirationDateTime) {
        return new ExpirationSpec(expirationDateTime, DEFAULT_ZONE);
    }
}
