package com.hct.options;

import org.springframework.stereotype.Service;

import java.util.List;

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

    public OptionResult evaluate(PriceFromSigmaRequest request, java.time.LocalDate valuationDate) {
        return evaluate(request, ValuationTime.afterClose(valuationDate));
    }

    public OptionResult evaluate(SolveFromMarketPriceRequest request, java.time.LocalDate valuationDate) {
        return evaluate(request, ValuationTime.afterClose(valuationDate));
    }

    public OptionResult evaluate(PriceFromSigmaRequest request, ValuationTime valuationTime) {
        if (!valuationTime.valuationDateTime().isBefore(request.contract().expiration().expirationDateTime())) {
            return expiredResult(request.contract(), request.spot(), request.positionType());
        }

        OptionInputs legacy = toLegacyInputs(
                request.contract(),
                valuationTime,
                request.spot(),
                request.riskFreeRate(),
                request.dividendSpec(),
                request.positionType(),
                PricingMode.FROM_SIGMA,
                request.sigma(),
                null
        );
        return evaluate(legacy);
    }

    public OptionResult evaluate(SolveFromMarketPriceRequest request, ValuationTime valuationTime) {
        if (!valuationTime.valuationDateTime().isBefore(request.contract().expiration().expirationDateTime())) {
            return expiredResult(request.contract(), request.spot(), request.positionType());
        }

        OptionInputs legacy = toLegacyInputs(
                request.contract(),
                valuationTime,
                request.spot(),
                request.riskFreeRate(),
                request.dividendSpec(),
                request.positionType(),
                PricingMode.FROM_MARKET_PRICE,
                null,
                request.marketPrice()
        );
        return evaluate(legacy);
    }

    private OptionInputs toLegacyInputs(
            OptionContract contract,
            ValuationTime valuationTime,
            double spot,
            double riskFreeRate,
            DividendSpec dividendSpec,
            PositionType positionType,
            PricingMode pricingMode,
            Double sigma,
            Double marketPrice
    ) {
        double t = DayCount.act365f(
                valuationTime.valuationDateTime(),
                valuationTime.zoneId(),
                contract.expiration().expirationDateTime(),
                contract.expiration().zoneId()
        );

        double q = 0.0;
        DividendMode dividendMode;
        List<DividendDate> dividends;

        if (dividendSpec instanceof ContinuousDividendYield cd) {
            q = cd.yield();
            dividendMode = DividendMode.CONTINUOUS;
            dividends = List.of();
        } else if (dividendSpec instanceof DiscreteDividendSchedule ds) {
            q = 0.0;
            dividendMode = DividendMode.DISCRETE;
            dividends = ds.events().stream()
                    .map(e -> new DividendDate(e.amount(), e.exDate().toString()))
                    .toList();
        } else {
            throw new IllegalArgumentException("Unsupported dividendSpec: " + dividendSpec);
        }

        return new OptionInputs(
                contract.style(),
                contract.right(),
                spot,
                contract.strike(),
                t,
                riskFreeRate,
                q,
                pricingMode,
                sigma,
                marketPrice,
                null,
                null,
                dividends,
                dividendMode,
                positionType
        );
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
