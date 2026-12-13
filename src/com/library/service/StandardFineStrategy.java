package com.library.service;

/**
 * Flat daily penalty rate for overdue library items.
 */
public class StandardFineStrategy implements FineStrategy {
    private final double dailyRate;

    public StandardFineStrategy(double dailyRate) {
        if (dailyRate < 0) {
            throw new IllegalArgumentException("Daily rate cannot be negative.");
        }
        this.dailyRate = dailyRate;
    }

    @Override
    public double calculateFine(long overdueDays) {
        return overdueDays <= 0 ? 0.0 : overdueDays * dailyRate;
    }
}
