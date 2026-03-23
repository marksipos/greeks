package com.hct.options;

import static java.lang.Math.*;
import static org.apache.commons.math3.special.Erf.erf;

public class EuropeanBSMModel implements OptionModel {

    private static double normCdf(double x) {
        return 0.5 * (1.0 + erf(x / sqrt(2.0)));
    }
    private static double normPdf(double x) {
        return exp(-0.5 * x*x) / sqrt(2.0 * PI);
    }
    private static double d1(double S, double K, double t, double r, double q, double sigma) {
        return (log(S/K) + (r - q + 0.5*sigma*sigma)*t) / (sigma*sqrt(t));
    }
    private static double d2(double d1, double sigma, double t) { return d1 - sigma*sqrt(t); }

    @Override
    public double price(OptionInputs x, double sigma) {
        ResolvedInputs r = ResolvedInputs.resolve(x);
        double S=r.S, K=r.K, t=r.t, rf=r.r, q=r.q;
        double d1 = d1(S, K, t, rf, q, sigma), d2 = d2(d1, sigma, t);
        double df_r = exp(-rf*t), df_q = exp(-q*t);
        boolean call = r.right == OptionRight.CALL;
        if (call) {
            return S*df_q*normCdf(d1) - K*df_r*normCdf(d2);
        } else {
            return K*df_r*normCdf(-d2) - S*df_q*normCdf(-d1);
        }
    }

    @Override
    public Greeks greeks(OptionInputs x, double sigma) {
        ResolvedInputs r = ResolvedInputs.resolve(x);
        double S=r.S, K=r.K, t=r.t, rf=r.r, q=r.q;
        double d1 = d1(S, K, t, rf, q, sigma), d2 = d2(d1, sigma, t);
        double df_q = exp(-q*t), df_r = exp(-rf*t);
        boolean call = r.right == OptionRight.CALL;

        double delta = df_q * (call ?  normCdf(d1) : (normCdf(d1) - 1.0));
        double gamma = df_q * normPdf(d1) / (S * sigma * sqrt(t));
        // Scale vega to per 1 vol point (0.01)
        double vega  = (S * df_q * normPdf(d1) * sqrt(t)) / 100.0;
        double theta_call = - (S*df_q*normPdf(d1)*sigma) / (2*sqrt(t))
                            - rf*K*df_r*(normCdf(d2))
                            + q*S*df_q*(normCdf(d1));
        double theta_put  = - (S*df_q*normPdf(d1)*sigma) / (2*sqrt(t))
                            + rf*K*df_r*(normCdf(-d2))
                            - q*S*df_q*(normCdf(-d1));
        double theta = call ? theta_call : theta_put;
        double rho   = ((call ?  K*t*df_r*normCdf(d2) : -K*t*df_r*normCdf(-d2)))/100.00;
        return new Greeks(delta, gamma, vega, theta, rho);
    }

    @Override
    public double impliedVol(OptionInputs x, double marketPrice) {
        double lo = 1e-4, hi = 5.0, mid = 0;
        for (int i=0; i<100; i++) {
            mid = 0.5*(lo+hi);
            double diff = price(x, mid) - marketPrice;
            if (abs(diff) < 1e-8) break;
            double diffLo = price(x, lo) - marketPrice;
            if (diffLo * diff <= 0) hi = mid; else lo = mid;
        }
        return mid;
    }
}
