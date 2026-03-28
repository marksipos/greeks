package com.hct.options;

import java.util.List;

public record DiscreteDividendSchedule(List<DividendEvent> events) implements DividendSpec {
    public DiscreteDividendSchedule {
        if (events == null) {
            throw new IllegalArgumentException("events is required");
        }
        events = List.copyOf(events);
    }

    public static DiscreteDividendSchedule empty() {
        return new DiscreteDividendSchedule(List.of());
    }
}
