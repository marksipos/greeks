package com.hct.options;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/options")
public class OptionController {

    private final OptionGreeksService svc;

    public OptionController(OptionGreeksService svc) {
        this.svc = svc;
    }

    @PostMapping("/evaluate")
    public OptionResult evaluate(@RequestBody OptionInputs inputs) {
        return svc.evaluate(inputs);
    }
}
