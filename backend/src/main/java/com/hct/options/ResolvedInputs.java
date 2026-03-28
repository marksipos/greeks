package com.hct.options;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Utility to resolve dates into year fractions and filter dividends to (0,T). */
public class ResolvedInputs {
    public final OptionStyle style;
    public final DividendMode dividendMode;
    public final OptionRight right;
    public final double S, K, t, r, q;
    public final Double sigma, marketPrice;
    public final List<DividendTau> divs; // discrete dividends as (amount, tau in years)

    public record DividendTau(double amount, double tauYears) {}

    private ResolvedInputs(OptionStyle style, DividendMode dividendMode, OptionRight right, double s, double k, double t, double r, double q,
                           Double sigma, Double marketPrice, List<DividendTau> divs) {
        this.style = style;
        this.dividendMode = dividendMode;
        this.right = right; this.S = s; this.K = k; this.t = t; this.r = r; this.q = q;
        this.sigma = sigma; this.marketPrice = marketPrice; this.divs = divs;
    }

    public static ResolvedInputs resolve(OptionInputs x) {
        double tYears;
        if (x.valuationDate() != null && x.expiryDate() != null) {
            java.time.LocalDate val = java.time.LocalDate.parse(x.valuationDate());
            java.time.LocalDate exp = java.time.LocalDate.parse(x.expiryDate());
            tYears = DayCount.act365f(val, exp);
            if (val.isAfter(exp)) {
                throw new IllegalArgumentException("valuationDate must be before or on expiryDate");
            }
            //if (tYears <= 0) throw new IllegalArgumentException("expiryDate must be after valuationDate");
        } else {
            tYears = x.t();
        }

        double resolvedQ = x.q();
        List<DividendTau> ds = new ArrayList<>();
        if (x.dividendMode() == DividendMode.DISCRETE) {
            // Avoid double-counting: ignore continuous q in DISCRETE mode.
            resolvedQ = 0.0;
            if (x.dividends() != null) {
                java.time.LocalDate val = (x.valuationDate()!=null) ? java.time.LocalDate.parse(x.valuationDate()) : null;
                java.time.LocalDate exp = (x.expiryDate()!=null) ? java.time.LocalDate.parse(x.expiryDate()) : null;
                if (val != null && exp != null) {
                    for (DividendDate d : x.dividends()) {
                        java.time.LocalDate exd = java.time.LocalDate.parse(d.exDate());
                        double tau = DayCount.act365f(val, exd);
                        if (tau > 0 && tau < tYears) {
                            ds.add(new DividendTau(d.amount(), tau));
                        }
                    }
                    ds.sort(Comparator.comparingDouble(DividendTau::tauYears));
                }
            }
        } else {
            // CONTINUOUS mode: ignore discrete dividends entirely.
            ds = java.util.Collections.emptyList();
        }
        return new ResolvedInputs(x.style(), x.dividendMode(), x.right(), x.S(), x.K(), tYears, x.r(), resolvedQ,
                                  x.sigma(), x.marketPrice(), ds);
    }
}
