package com.hct.options;

public record SolveFromMarketPriceRequest(
        OptionContract contract,
        double spot,
        double riskFreeRate,
        DividendSpec dividendSpec,
        PositionType positionType,
        double marketPrice
) implements OptionRequest {
    public SolveFromMarketPriceRequest {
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
        if (marketPrice <= 0.0) {
            throw new IllegalArgumentException("marketPrice must be > 0");
        }
    }
}
