package com.library.strategy;

import java.math.BigDecimal;

@FunctionalInterface
public interface FineStrategy {
    BigDecimal calculate(long overdueDays);
}
