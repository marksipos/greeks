package com.hct.options;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static java.lang.Math.*;

/**
 * American CRR binomial with discrete CASH dividends by date:
 * - Dates are resolved via ResolvedInputs (ACT/365F).
 * - When crossing an ex-date during backward induction, apply S_post = S_pre - D and interpolate.
 * - Keeps continuous yield q as well (for residual proportional effects).
 */
public class AmericanCRRModel implements OptionModel {

    private static final int DEFAULT_STEPS = 500;
    private static final double EPS = 1e-10;

    @Override
    public double price(OptionInputs x, double sigma) {
        ResolvedInputs rx = ResolvedInputs.resolve(x);
        return priceInternal(rx, sigma, DEFAULT_STEPS);
    }

    private double priceInternal(ResolvedInputs x, double sigma, int steps) {
        double S0=x.S, K=x.K, T=x.t, r=x.r, q=x.q;
        double dt = T/steps, u = exp(sigma*sqrt(dt)), d = 1.0/u;
        double disc = exp(-r*dt);
        double p = (exp((r - q)*dt) - d) / (u - d);

        // Precompute stock grid
        List<double[]> stockGrid = new ArrayList<>(steps+1);
        for (int j=0; j<=steps; j++) {
            double[] Sj = new double[j+1];
            for (int i=0; i<=j; i++) {
                Sj[i] = S0 * pow(u, j - i) * pow(d, i);
            }
            stockGrid.add(Sj);
        }

        // Map discrete dividends to step indices
        boolean[] isDivStep = new boolean[steps+1];
        double[] divAmountAtStep = new double[steps+1];
        if (x.divs != null && !x.divs.isEmpty()) {
            List<ResolvedInputs.DividendTau> ds = new ArrayList<>(x.divs);
            ds.sort(Comparator.comparingDouble(ResolvedInputs.DividendTau::tauYears));
            for (ResolvedInputs.DividendTau dv : ds) {
                double tau = min(max(dv.tauYears(), 0.0), T);
                int j = (int) round(tau / T * steps);
                j = max(1, min(steps-1, j));
                isDivStep[j] = true;
                divAmountAtStep[j] += dv.amount();
            }
        }

        // Terminal payoff
        double[] V = new double[steps+1];
        for (int i=0; i<=steps; i++) {
            double ST = stockGrid.get(steps)[i];
            V[i] = payoff(x.right, ST, K);
        }

        for (int j = steps-1; j >= 0; j--) {
            double[] Vprev = new double[j+1];
            for (int i=0; i<=j; i++) {
                double hold = disc * (p * V[i] + (1.0 - p) * V[i+1]);
                double S_pre = stockGrid.get(j)[i];
                double exercise = payoff(x.right, S_pre, K);
                Vprev[i] = max(hold, exercise);
            }

            if (isDivStep[j+1]) {
                double D = divAmountAtStep[j+1];
                double[] Vafter = Vprev.clone();
                for (int i=0; i<=j; i++) {
                    double S_pre = stockGrid.get(j)[i];
                    double S_post = max(S_pre - D, EPS);
                    double cont = interpolateOnLayer(stockGrid.get(j), Vafter, S_post);
                    double exercise = payoff(x.right, S_pre, K);
                    Vprev[i] = max(cont, exercise);
                }
            }

            V = Vprev;
        }
        return V[0];
    }

    private static double payoff(OptionRight right, double S, double K) {
        return (right==OptionRight.CALL)? max(0,S-K) : max(0,K-S);
    }

    private static double interpolateOnLayer(double[] Sgrid, double[] Vlayer, double S) {
        int n = Sgrid.length;
        if (S <= Sgrid[n-1]) return Vlayer[n-1];
        if (S >= Sgrid[0])   return Vlayer[0];
        int k = 0;
        while (k < n-1 && !(Sgrid[k] >= S && S >= Sgrid[k+1])) k++;
        double x1 = Sgrid[k],     y1 = Vlayer[k];
        double x2 = Sgrid[k+1],   y2 = Vlayer[k+1];
        double w = (S - x2) / (x1 - x2);
        return y1 * w + y2 * (1.0 - w);
    }

    @Override
    public Greeks greeks(OptionInputs x, double sigma) {
        ResolvedInputs rx = ResolvedInputs.resolve(x);
        double hS = max(0.25, 1e-3 * rx.S);
        double hT = 1.0 / 365.0;
        double hV = 0.005;
        double hR = 0.0005;

        double base = price(x, sigma);

        OptionInputs upS = new OptionInputs(x.style(), x.right(), rx.S+hS, rx.K, rx.t, rx.r, rx.q,
                PricingMode.FROM_SIGMA, sigma, null,
                x.valuationDate(), x.expiryDate(), x.dividends());
        OptionInputs dnS = new OptionInputs(x.style(), x.right(), rx.S-hS, rx.K, rx.t, rx.r, rx.q,
                PricingMode.FROM_SIGMA, sigma, null,
                x.valuationDate(), x.expiryDate(), x.dividends());
        double upSv = price(upS, sigma), dnSv = price(dnS, sigma);

        double delta = (upSv - dnSv) / (2*hS);
        double gamma = (upSv - 2*base + dnSv) / (hS*hS);
        double vega  = (price(x, sigma + hV) - base) / hV;

        OptionInputs tLess = new OptionInputs(x.style(), x.right(), rx.S, rx.K, rx.t-hT, rx.r, rx.q,
                PricingMode.FROM_SIGMA, sigma, null,
                null, null, x.dividends());
        double theta = (price(tLess, sigma) - base) / (-hT);

        OptionInputs rUp = new OptionInputs(x.style(), x.right(), rx.S, rx.K, rx.t, rx.r+hR, rx.q,
                PricingMode.FROM_SIGMA, sigma, null,
                x.valuationDate(), x.expiryDate(), x.dividends());
        double rho = (price(rUp, sigma) - base) / hR;

        return new Greeks(delta, gamma, vega, theta, rho);
    }

    @Override
    public double impliedVol(OptionInputs x, double marketPrice) {
        double lo = 1e-4, hi = 5.0, mid = 0;
        for (int i=0;i<80;i++) {
            mid = 0.5*(lo+hi);
            double diff = price(x, mid) - marketPrice;
            if (abs(diff) < 1e-7) break;
            double diffLo = price(x, lo) - marketPrice;
            if (diffLo * diff <= 0) hi = mid; else lo = mid;
        }
        return mid;
    }
}
