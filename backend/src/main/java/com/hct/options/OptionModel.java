package com.hct.options;
public interface OptionModel {
    double price(OptionInputs x, double sigma);
    Greeks greeks(OptionInputs x, double sigma);
    double impliedVol(OptionInputs x, double marketPrice);
}
