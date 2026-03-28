package com.hct.options;

public interface OptionModel {
    double price(ResolvedInputs x, double sigma);
    Greeks greeks(ResolvedInputs x, double sigma);
    double impliedVol(ResolvedInputs x, double marketPrice);
}
