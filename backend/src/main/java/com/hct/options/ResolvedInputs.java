package com.hct.options;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Fully resolved numeric inputs for pricing models. */
public class ResolvedInputs {
    public final OptionStyle style;
    public final OptionRight right;
    public final double S, K, t, r, q;
    public final List<DividendTau> divs;

    public record DividendTau(double amount, double tauYears) {}

    public ResolvedInputs(OptionStyle style,
                          OptionRight right,
                          double s,
                          double k,
                          double t,
                          double r,
                          double q,
                          List<DividendTau> divs) {
        this.style = style;
        this.right = right;
        this.S = s;
        this.K = k;
        this.t = t;
        this.r = r;
        this.q = q;
        this.divs = divs;
    }

    public static ResolvedInputs resolve(OptionRequest request, ValuationTime valuationTime) {
        OptionContract contract;
        double spot;
        double riskFreeRate;
        DividendSpec dividendSpec;

        if (request instanceof PriceFromSigmaRequest r) {
            contract = r.contract();
            spot = r.spot();
            riskFreeRate = r.riskFreeRate();
            dividendSpec = r.dividendSpec();
        } else if (request instanceof SolveFromMarketPriceRequest r) {
            contract = r.contract();
            spot = r.spot();
            riskFreeRate = r.riskFreeRate();
            dividendSpec = r.dividendSpec();
        } else {
            throw new IllegalStateException("Unsupported request type: " + request.getClass().getName());
        }

        double tYears = DayCount.act365f(
                valuationTime.valuationDateTime(),
                valuationTime.zoneId(),
                contract.expiration().expirationDateTime(),
                contract.expiration().zoneId()
        );
        if (tYears < 0.0) {
            tYears = 0.0;
        }

        double resolvedQ = 0.0;
        List<DividendTau> ds = new ArrayList<>();

        if (dividendSpec instanceof ContinuousDividendYield cd) {
            resolvedQ = cd.yield();
        } else if (dividendSpec instanceof DiscreteDividendSchedule dd) {
            for (DividendEvent e : dd.events()) {
                LocalDateTime exDateTime = e.exDate().atTime(0, 0);
                double tau = DayCount.act365f(
                        valuationTime.valuationDateTime(),
                        valuationTime.zoneId(),
                        exDateTime,
                        valuationTime.zoneId()
                );
                if (tau > 0.0 && tau < tYears) {
                    ds.add(new DividendTau(e.amount(), tau));
                }
            }
            ds.sort(Comparator.comparingDouble(DividendTau::tauYears));
        } else {
            throw new IllegalStateException("Unsupported dividend spec: " + dividendSpec.getClass().getName());
        }

        return new ResolvedInputs(
                contract.style(),
                contract.right(),
                spot,
                contract.strike(),
                tYears,
                riskFreeRate,
                resolvedQ,
                ds
        );
    }
}
