package com.hct.options;

public sealed interface OptionRequest permits PriceFromSigmaRequest, SolveFromMarketPriceRequest {
    PositionType positionType();
}
