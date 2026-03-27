package com.hct.options;

import java.util.List;

/**
 * Inputs for option analytics.
 *
 * Either supply (t) OR supply (valuationDate, expiryDate) as ISO-8601 "yyyy-MM-dd".
 * If both are supplied, dates take precedence.
 *
 * Dividends: provide discrete CASH dividends as date strings.
 *
 * pricingMode makes the caller intent explicit:
 * - FROM_SIGMA: provide sigma
 * - FROM_MARKET_PRICE: provide marketPrice
 */
public record OptionInputs(
        OptionStyle style,
        OptionRight right,
        double S, double K,
        Double t,                 // years to expiry; may be null if dates provided
        double r, double q,
        PricingMode pricingMode,
        Double sigma,             // null if solving for IV
        Double marketPrice,       // null if pricing from sigma
        String valuationDate,     // ISO "yyyy-MM-dd" (optional)
        String expiryDate,        // ISO "yyyy-MM-dd" (optional)
        java.util.List<DividendDate> dividends,
        DividendMode dividendMode,
        PositionType positionType// ex-dates as strings
) {
    public OptionInputs {
        if (S <= 0 || K <= 0) throw new IllegalArgumentException("S and K must be > 0");
        if ((valuationDate == null || expiryDate == null) && (t == null || t <= 0)) {
            throw new IllegalArgumentException("Provide either positive t (years) OR valuationDate+expiryDate.");
        }
        if (pricingMode == null) {
            throw new IllegalArgumentException("pricingMode is required");
        }

        if (positionType == null) {
            throw new IllegalArgumentException("positionType is required");
        }

        if (dividendMode == null) {
            throw new IllegalArgumentException("dividendMode is required");
        }

        switch (pricingMode) {
            case FROM_SIGMA -> {
                if (sigma == null || sigma <= 0) {
                    throw new IllegalArgumentException("sigma must be provided for FROM_SIGMA");
                }
            }
            case FROM_MARKET_PRICE -> {
                if (marketPrice == null || marketPrice <= 0) {
                    throw new IllegalArgumentException("marketPrice must be provided for FROM_MARKET_PRICE");
                }
            }
        }

        switch (dividendMode) {
            case CONTINUOUS -> {
                if (dividends != null && !dividends.isEmpty()) {
                    throw new IllegalArgumentException("CONTINUOUS dividendMode requires dividends to be null or empty");
                }
            }
            case DISCRETE -> {
                // In DISCRETE mode, q should normally be zero to avoid double counting.
                // Resolver will ignore q and use discrete dividend events.
            }
        }
    }
}
