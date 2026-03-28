package com.hct.options;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/options")
public class OptionController {

    private final OptionGreeksService svc;

    public OptionController(OptionGreeksService svc) {
        this.svc = svc;
    }

    @PostMapping("/evaluate/from-sigma")
    public OptionResult evaluateFromSigma(@RequestBody PriceFromSigmaRequest request,
                                          @RequestParam("valuationDate") String valuationDate) {
        return svc.evaluate(request, LocalDate.parse(valuationDate));
    }

    @PostMapping("/evaluate/from-market-price")
    public OptionResult evaluateFromMarketPrice(@RequestBody SolveFromMarketPriceRequest request,
                                                @RequestParam("valuationDate") String valuationDate) {
        return svc.evaluate(request, LocalDate.parse(valuationDate));
    }
}
