package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a borrowing transaction linking a Member and a LibraryItem.
 */
public class LoanTransaction {
    private final String loanId;
    private final String itemId;
    private final String memberId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double finePaid;

    public LoanTransaction(String loanId, String itemId, String memberId, LocalDate issueDate, LocalDate dueDate) {
        this.loanId = Objects.requireNonNull(loanId);
        this.itemId = Objects.requireNonNull(itemId);
        this.memberId = Objects.requireNonNull(memberId);
        this.issueDate = Objects.requireNonNull(issueDate);
        this.dueDate = Objects.requireNonNull(dueDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public long getOverdueDays(LocalDate referenceDate) {
        LocalDate effectiveDate = isReturned() ? returnDate : referenceDate;
        long days = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        return Math.max(0, days);
    }

    public void markReturned(LocalDate returnDate, double fineAmount) {
        if (isReturned()) {
            throw new IllegalStateException("Loan " + loanId + " has already been returned.");
        }
        this.returnDate = Objects.requireNonNull(returnDate);
        this.finePaid = Math.max(0.0, fineAmount);
    }

    public String getLoanId() {
        return loanId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFinePaid() {
        return finePaid;
    }

    @Override
    public String toString() {
        String status = isReturned()
                ? String.format("RETURNED on %s (Fine: $%.2f)", returnDate, finePaid)
                : String.format("ACTIVE (Due: %s)", dueDate);
        return String.format("Loan %-8s | Item: %-8s | Member: %-8s | Issued: %s | %s",
                loanId, itemId, memberId, issueDate, status);
    }
}
