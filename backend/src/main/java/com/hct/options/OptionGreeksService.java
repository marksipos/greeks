package com.hct.options;

import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class OptionGreeksService {

    public OptionResult evaluate(PriceFromSigmaRequest request, LocalDate valuationDate) {
        return evaluate(request, ValuationTime.afterClose(valuationDate));
    }

    public OptionResult evaluate(SolveFromMarketPriceRequest request, LocalDate valuationDate) {
        return evaluate(request, ValuationTime.afterClose(valuationDate));
    }

    public OptionResult evaluate(PriceFromSigmaRequest request, ValuationTime valuationTime) {
        if (!valuationTime.valuationDateTime().isBefore(request.contract().expiration().expirationDateTime())) {
            return expiredResult(request.contract(), request.spot(), request.positionType());
        }

        ResolvedInputs resolved = ResolvedInputs.resolve(request, valuationTime);
        OptionModel model = OptionModelFactory.forStyle(resolved.style);

        double resolvedSigma = request.sigma();
        double resolvedPrice = model.price(resolved, resolvedSigma);
        Greeks unitGreeks = model.greeks(resolved, resolvedSigma);

        return signedResult(resolvedPrice, resolvedSigma, unitGreeks, request.positionType());
    }

    public OptionResult evaluate(SolveFromMarketPriceRequest request, ValuationTime valuationTime) {
        if (!valuationTime.valuationDateTime().isBefore(request.contract().expiration().expirationDateTime())) {
            return expiredResult(request.contract(), request.spot(), request.positionType());
        }

        ResolvedInputs resolved = ResolvedInputs.resolve(request, valuationTime);
        OptionModel model = OptionModelFactory.forStyle(resolved.style);

        double resolvedSigma = model.impliedVol(resolved, request.marketPrice());
        double resolvedPrice = model.price(resolved, resolvedSigma);
        Greeks unitGreeks = model.greeks(resolved, resolvedSigma);

        return signedResult(resolvedPrice, resolvedSigma, unitGreeks, request.positionType());
    }

    private OptionResult signedResult(double price, double sigma, Greeks unitGreeks, PositionType positionType) {
        double m = positionType.multiplier();

        Greeks signedGreeks = new Greeks(
                unitGreeks.delta() * m,
                unitGreeks.gamma() * m,
                unitGreeks.vega() * m,
                unitGreeks.theta() * m,
                unitGreeks.rho() * m
        );

        return new OptionResult(price, sigma, signedGreeks);
    }

    private OptionResult expiredResult(OptionContract contract, double spot, PositionType positionType) {
        double intrinsic = switch (contract.right()) {
            case CALL -> Math.max(0.0, spot - contract.strike());
            case PUT -> Math.max(0.0, contract.strike() - spot);
        };

        double signedPrice = intrinsic * positionType.multiplier();
        return new OptionResult(signedPrice, 0.0, new Greeks(0.0, 0.0, 0.0, 0.0, 0.0));
    }
}
