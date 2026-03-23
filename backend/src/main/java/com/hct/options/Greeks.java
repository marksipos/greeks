package com.hct.options;


public record Greeks(double delta, double gamma, double vega, double theta, double rho) {
    @Override
    public double delta() {
        return delta;
    }

    @Override
    public double gamma() {
        return gamma;
    }

    @Override
    public double vega() {
        return vega;
    }

    @Override
    public double theta() {
        return theta;
    }

    @Override
    public double rho() {
        return rho;
    }

    public double dailyTheta() {
        return theta/365;
    }

}
