package com.hct.options;

/** Discrete CASH dividend specified by calendar ex-date (ISO yyyy-MM-dd) */
public record DividendDate(double amount, String exDate) {
    public DividendDate {
        if (amount < 0) throw new IllegalArgumentException("Dividend amount must be >= 0");
        if (exDate == null || exDate.isBlank())
            throw new IllegalArgumentException("exDate (yyyy-MM-dd) required");
    }
}
