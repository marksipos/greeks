import com.hct.options.DividendMode;
import com.hct.options.Greeks;
import com.hct.options.OptionInputs;
import com.hct.options.OptionResult;
import com.hct.options.OptionRight;
import com.hct.options.OptionGreeksService;
import com.hct.options.OptionStyle;
import com.hct.options.PositionType;
import com.hct.options.PricingMode;
import org.junit.jupiter.api.Test;

import java.text.DecimalFormat;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OptionGreeksServiceTest {


    private OptionGreeksService greeksService = new OptionGreeksService();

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

        OptionInputs priceInputs = new OptionInputs(
                OptionStyle.AMERICAN,
                OptionRight.CALL,
                spot,
                strike,
                null,                   // use valuationDate/expiryDate instead of t
                riskFreeRate,
                dividendYield,
                PricingMode.FROM_MARKET_PRICE,
                sigma,                  // price from sigma
                marketPrice,
                "2026-03-02",
                "2026-04-17",
                Collections.emptyList(),
                DividendMode.DISCRETE,
                PositionType.LONG
        );
        OptionResult result = greeksService.evaluate(priceInputs);

        assertNotNull(result);

        assertTrue(result.price() > 0.0);

        Greeks greeks = result.greeks();
        PowerOptGreeks powerOpt = new PowerOptGreeks("0.513	0.0095	-0.1839	0.57 0.2925	");
        System.out.println("PowerOptGreeks: " + powerOpt);
        System.out.println(String.format("iv: %4.4f %s", result.iv(), toString(greeks)));
        assertNotNull(greeks);
        assertTrue(greeks.delta() > 0.0 && greeks.delta() < 1.0);
        assertTrue(greeks.gamma() >= 0.0);
        assertTrue(greeks.vega() > 0.0);


    }
    @Test
    public void badTheta() {
        double spot =  398.55;
        double strike = 395.00;
        double riskFreeRate = 0.0359;
        double dividendYield = 0.0091;
        Double sigma = null;
        double marketPrice = 19.53;

        OptionInputs priceInputs = new OptionInputs(
                OptionStyle.AMERICAN,
                OptionRight.CALL,
                spot,
                strike,
                null,                   // use valuationDate/expiryDate instead of t
                riskFreeRate,
                dividendYield,
                PricingMode.FROM_MARKET_PRICE,
                sigma,                  // price from sigma
                marketPrice,
                "2026-03-02",
                "2026-04-17",
                Collections.emptyList(),
                DividendMode.DISCRETE,
                PositionType.LONG
        );
        OptionResult result = greeksService.evaluate(priceInputs);

        assertNotNull(result);

        assertTrue(result.price() > 0.0);

        Greeks greeks = result.greeks();


        PowerOptGreeks  powerOpt = new PowerOptGreeks("0.566	0.0092	-0.1956	0.56	0.3003"	);

        System.out.println("Expected Greeks: "+ powerOpt);

        System.out.println(String.format("iv: %4.4f %s", result.iv(), toString(greeks)));
        assertNotNull(greeks);
        assertTrue(greeks.delta() > 0.0 && greeks.delta() < 1.0);
        assertTrue(greeks.gamma() >= 0.0);
        assertTrue(greeks.vega() > 0.0);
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

}

