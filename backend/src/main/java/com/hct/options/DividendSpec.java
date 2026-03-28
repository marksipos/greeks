package com.hct.options;

public sealed interface DividendSpec permits ContinuousDividendYield, DiscreteDividendSchedule {}
