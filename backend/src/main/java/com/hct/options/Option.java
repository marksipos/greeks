package com.hct.options;

import java.time.LocalDate;

public class Option {
    private String underlying;
    private LocalDate expiration;
    private double strike;

    private double last;
    private OptionRight right;
    private OptionStyle style = OptionStyle.AMERICAN;

    public Option(String underlying, LocalDate expiration, double strike, OptionRight right) {
        this.underlying = underlying;
        this.expiration = expiration;
        this.strike     = strike;
        this.right = right;
    }


    public String getUnderlying() {
        return underlying;
    }

    public void setUnderlying(String underlying) {
        this.underlying = underlying;
    }

    public LocalDate getExpiration() {
        return expiration;
    }

    public void setExpiration(LocalDate expiration) {
        this.expiration = expiration;
    }

    public double getStrike() {
        return strike;
    }

    public void setStrike(double strike) {
        this.strike = strike;
    }

    public double getLast() {
        return last;
    }

    public void setLast(double last) {
        this.last = last;
    }

    public OptionRight getRight() {
        return right;
    }

    public void setRight(OptionRight right) {
        this.right = right;
    }

    public OptionStyle getStyle() {
        return style;
    }

    public void setStyle(OptionStyle style) {
        this.style = style;
    }
}
