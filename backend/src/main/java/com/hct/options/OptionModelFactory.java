package com.hct.options;
public class OptionModelFactory {
    private static final OptionModel EUROPEAN = new EuropeanBSMModel();
    private static final OptionModel AMERICAN = new AmericanCRRModel();
    public static OptionModel forStyle(OptionStyle style) {
        return (style == OptionStyle.EUROPEAN) ? EUROPEAN : AMERICAN;
    }
}
