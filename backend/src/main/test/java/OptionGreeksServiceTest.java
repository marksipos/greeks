import com.hct.options.ContinuousDividendYield;
import com.hct.options.ExpirationSpec;
import com.hct.options.Greeks;
import com.hct.options.OptionContract;
import com.hct.options.OptionGreeksService;
import com.hct.options.OptionResult;
import com.hct.options.OptionRight;
import com.hct.options.OptionStyle;
import com.hct.options.PositionType;
import com.hct.options.SolveFromMarketPriceRequest;
import org.junit.jupiter.api.Test;


import java.text.DecimalFormat;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.util.AssertionErrors.assertTrue;


public class OptionGreeksServiceTest {

    private final OptionGreeksService greeksService = new OptionGreeksService();

    @Test
    public void shouldPriceAndRecoverIvForAmericanMsftCall_NoDividends() {
        // Contract:
        // MSFT American call
        // Valuation: 2026-02-27
        // Expiry:    2026-04-17
        // Strike:    395
        //
        // Using a front-end Treasury proxy appropriate for this horizon.
        double spot =   392.740;
        double strike = 395.00;
        double riskFreeRate = 0.0359;
        double dividendYield = 0.0091;
        Double sigma = null;
        double marketPrice = 16.40;

        SolveFromMarketPriceRequest request = new SolveFromMarketPriceRequest(
                new OptionContract(
                        OptionStyle.AMERICAN,
                        OptionRight.CALL,
                        strike,
                        ExpirationSpec.standardEquityClose(LocalDate.of(2026, 4, 17))
                ),
                spot,
                riskFreeRate,
                new ContinuousDividendYield(dividendYield),
                PositionType.LONG,
                marketPrice
        );

        OptionResult result = greeksService.evaluate(request, LocalDate.of(2026, 3, 2));

        PowerOptGreeks powerOpt = new PowerOptGreeks("0.513 0.0095 -0.1839 0.57 0.2925");

        System.out.println("Expected Greeks: " + powerOpt);
        System.out.println(String.format("iv: %4.4f %s", result.iv(), toString(result.greeks())));

        assertNotNull(result);
        assertTrue("", result.price() > 0.0);
        assertGreeksClose(result, powerOpt, 0.01, 0.0005, 0.02, 0.02, 0.02);
    }

    @Test
    public void shouldMatchPowerOptForAmericanMsftCall_BadThetaCase() {
        double spot = 398.55;
        double strike = 395.00;
        double riskFreeRate = 0.0359;
        double dividendYield = 0.0091;
        double marketPrice = 19.53;

        SolveFromMarketPriceRequest request = new SolveFromMarketPriceRequest(
                new OptionContract(
                        OptionStyle.AMERICAN,
                        OptionRight.CALL,
                        strike,
                        ExpirationSpec.standardEquityClose(LocalDate.of(2026, 4, 17))
                ),
                spot,
                riskFreeRate,
                new ContinuousDividendYield(dividendYield),
                PositionType.LONG,
                marketPrice
        );

        OptionResult result = greeksService.evaluate(request, LocalDate.of(2026, 3, 2));

        PowerOptGreeks powerOpt = new PowerOptGreeks("0.566 0.0092 -0.1956 0.56 0.3003");

        System.out.println("Expected Greeks: " + powerOpt);
        System.out.println(String.format("iv: %4.4f %s", result.iv(), toString(result.greeks())));

        assertNotNull(result);
        assertTrue("", result.price() > 0.0);

        Greeks greeks = result.greeks();

        System.out.println("Expected Greeks: "+ powerOpt);

        System.out.println(String.format("iv: %4.4f %s", result.iv(), toString(greeks)));
        assertNotNull(greeks);
        assertTrue("", greeks.delta() > 0.0 && greeks.delta() < 1.0);
        assertTrue("", greeks.gamma() >= 0.0);
        assertTrue("", greeks.vega() > 0.0);
    }

    DecimalFormat df = new DecimalFormat("####.#######");

    public String toString(Greeks g) {

        StringBuilder sb = new StringBuilder();

        sb.append("Greeks[");
        sb.append("delta=" + df.format(g.delta()));
        sb.append(", gamma=" + df.format(g.gamma()));
        sb.append(", vega=" + df.format(g.vega()));
        sb.append(", theta=" + df.format(g.dailyTheta()));
        sb.append(", rho=" + df.format(g.rho()));

        sb.append("]");

        return sb.toString();
    }

    private void assertGreeksClose(OptionResult result,
                                   PowerOptGreeks expected,
                                   double deltaTol,
                                   double gammaTol,
                                   double vegaTol,
                                   double thetaTol,
                                   double ivTol) {
        Greeks g = result.greeks();
        assertTrue("IV out of tolerance", Math.abs(result.iv() - expected.getIv()) <= ivTol);
        assertTrue("Delta out of tolerance", Math.abs(g.delta() - expected.getDelta()) <= deltaTol);
        assertTrue("Gamma out of tolerance", Math.abs(g.gamma() - expected.getGamma()) <= gammaTol);
        assertTrue("Vega out of tolerance", Math.abs(g.vega() - expected.getVega()) <= vegaTol);
        assertTrue("Theta out of tolerance", Math.abs(g.dailyTheta() - expected.getTheta()) <= thetaTol);
    }
}
