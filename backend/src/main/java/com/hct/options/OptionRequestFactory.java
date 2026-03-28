package com.hct.options;

import java.util.List;

public final class OptionRequestFactory {

    private OptionRequestFactory() {
    }

    public static SolveFromMarketPriceRequest fromContinuous(
            PositionType positionType,
            Option option,
            double spot,
            double marketPrice,
            double yield,
            double riskFreeRate
    ) {
        return new SolveFromMarketPriceRequest(
                new OptionContract(
                        option.getStyle(),
                        option.getRight(),
                        option.getStrike(),
                        ExpirationSpec.standardEquityClose(option.getExpiration())
                ),
                spot,
                riskFreeRate,
                new ContinuousDividendYield(yield),
                positionType,
                marketPrice
        );
    }

    public static SolveFromMarketPriceRequest fromDiscrete(
            PositionType positionType,
            Option option,
            double spot,
            double marketPrice,
            List<DividendEvent> dividends,
            double riskFreeRate
    ) {
        return new SolveFromMarketPriceRequest(
                new OptionContract(
                        option.getStyle(),
                        option.getRight(),
                        option.getStrike(),
                        ExpirationSpec.standardEquityClose(option.getExpiration())
                ),
                spot,
                riskFreeRate,
                new DiscreteDividendSchedule(dividends),
                positionType,
                marketPrice
        );
    }
}
