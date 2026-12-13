package com.library.service;

/**
 * Escalating fine policy: $1.00/day for the first 7 overdue days, $2.50/day thereafter.
 */
public class TieredFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        if (overdueDays <= 7) {
            return overdueDays * 1.00;
        }
        return (7 * 1.00) + ((overdueDays - 7) * 2.50);
    }
}
