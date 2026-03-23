package com.hct.options;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/options")
public class OptionController {

    private final OptionService svc;

    public OptionController(OptionService svc) {
        this.svc = svc;
    }

    @PostMapping("/evaluate")
    public OptionResult evaluate(@RequestBody OptionInputs inputs) {
        return svc.evaluate(inputs);
    }
}
