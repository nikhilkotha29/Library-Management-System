package com.library.service;

/**
 * Strategy interface for calculating overdue penalties.
 * Allows fine policies to be swapped without modifying LibraryService (Open/Closed Principle).
 */
@FunctionalInterface
public interface FineStrategy {
    double calculateFine(long overdueDays);
}
