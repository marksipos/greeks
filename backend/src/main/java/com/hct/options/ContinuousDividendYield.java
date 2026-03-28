package com.hct.options;

public record ContinuousDividendYield(double yield) implements DividendSpec {
    public ContinuousDividendYield {
        if (yield < 0.0) {
            throw new IllegalArgumentException("yield must be >= 0");
        }
    }
}
