package com.hct.options;

import org.springframework.stereotype.Service;

@Service
public class OptionService {
    public OptionResult evaluate(OptionInputs x) {
        OptionModel model = OptionModelFactory.forStyle(x.style());
        double resolvedSigma;

        resolvedSigma = switch (x.pricingMode()) {
            case FROM_SIGMA -> x.sigma();
            case FROM_MARKET_PRICE -> model.impliedVol(x, x.marketPrice());
        };

        double resolvedPrice = model.price(x, resolvedSigma);
        Greeks greeks = model.greeks(x, resolvedSigma);

        return new OptionResult(resolvedPrice, resolvedSigma, greeks);
    }
}
