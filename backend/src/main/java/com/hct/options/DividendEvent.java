package com.hct.options;

import java.time.LocalDate;

public record DividendEvent(double amount, LocalDate exDate) {
    public DividendEvent {
        if (amount < 0.0) {
            throw new IllegalArgumentException("amount must be >= 0");
        }
        if (exDate == null) {
            throw new IllegalArgumentException("exDate is required");
        }
    }
}
