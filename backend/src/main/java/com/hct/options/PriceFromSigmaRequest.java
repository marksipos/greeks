package com.hct.options;

public record PriceFromSigmaRequest(
        OptionContract contract,
        double spot,
        double riskFreeRate,
        DividendSpec dividendSpec,
        PositionType positionType,
        double sigma
) implements OptionRequest {
    public PriceFromSigmaRequest {
        if (contract == null) {
            throw new IllegalArgumentException("contract is required");
        }
        if (spot <= 0.0) {
            throw new IllegalArgumentException("spot must be > 0");
        }
        if (dividendSpec == null) {
            throw new IllegalArgumentException("dividendSpec is required");
        }
        if (positionType == null) {
            throw new IllegalArgumentException("positionType is required");
        }
        if (sigma <= 0.0) {
            throw new IllegalArgumentException("sigma must be > 0");
        }
    }
}
