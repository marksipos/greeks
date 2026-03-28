package com.hct.options;

public record OptionContract(
        OptionStyle style,
        OptionRight right,
        double strike,
        ExpirationSpec expiration
) {
    public OptionContract {
        if (style == null) {
            throw new IllegalArgumentException("style is required");
        }
        if (right == null) {
            throw new IllegalArgumentException("right is required");
        }
        if (strike <= 0.0) {
            throw new IllegalArgumentException("strike must be > 0");
        }
    }
}
