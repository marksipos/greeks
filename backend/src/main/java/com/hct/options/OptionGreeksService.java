package com.hct.options;

import org.springframework.stereotype.Service;

@Service
public class OptionGreeksService {
    public OptionResult evaluate(OptionInputs x) {
        OptionModel model = OptionModelFactory.forStyle(x.style());
        double resolvedSigma;

        resolvedSigma = switch (x.pricingMode()) {
            case FROM_SIGMA -> x.sigma();
            case FROM_MARKET_PRICE -> model.impliedVol(x, x.marketPrice());
        };

        double resolvedPrice = model.price(x, resolvedSigma);
        Greeks unitGreeks = model.greeks(x, resolvedSigma);
        double m = x.positionType().multiplier();

        Greeks signedGreeks = new Greeks(
                unitGreeks.delta() * m,
                unitGreeks.gamma() * m,
                unitGreeks.vega() * m,
                unitGreeks.theta() * m,
                unitGreeks.rho() * m
        );

        return new OptionResult(resolvedPrice, resolvedSigma, signedGreeks);
    }
}
