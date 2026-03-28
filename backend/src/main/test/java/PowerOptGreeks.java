import java.text.DecimalFormat;

public class PowerOptGreeks {

    private double delta;
    private double gamma;
    private double theta;
    private double vega;
    private double iv;

    private static DecimalFormat df = new DecimalFormat("##0.####");

    public PowerOptGreeks(String line) {

        String greeks[] = line.split("\\s+");

        delta = Double.parseDouble(greeks[0]);
        gamma = Double.parseDouble(greeks[1]);
        theta = Double.parseDouble(greeks[2]);
        vega  = Double.parseDouble(greeks[3]);
        iv     = Double.parseDouble(greeks[4]);
    }

    @Override
    public String toString() {
        return String.format("iv %s delta: %s, gamma: %s, vega %s, theta %s ",
                df.format(iv),
                df.format(delta),
                df.format(gamma),
                df.format(vega),
                df.format(theta)
                );
    }

    public double getDelta() {
        return delta;
    }

    public double getGamma() {
        return gamma;
    }

    public double getTheta() {
        return theta;
    }

    public double getVega() {
        return vega;
    }

    public double getIv() {
        return iv;
    }
}
