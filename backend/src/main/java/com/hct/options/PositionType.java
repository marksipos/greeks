package com.hct.options;

public enum PositionType {
    LONG(1.0),
    SHORT(-1.0);

    private final double multiplier;

    PositionType(double multiplier) {
        this.multiplier = multiplier;
    }

    public double multiplier() {
        return multiplier;
    }
}
