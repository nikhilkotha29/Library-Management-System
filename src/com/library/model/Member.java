package com.library.model;

import com.library.exception.BorrowLimitExceededException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract representation of a registered library member.
 * Subclasses define role-specific borrowing quotas and loan durations.
 */
public abstract class Member {
    private final String memberId;
    private String name;
    private String email;
    private final Set<String> activeLoanIds = new HashSet<>();

    protected Member(String memberId, String name, String email) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required.");
        }
        this.memberId = memberId.trim().toUpperCase();
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
    }

    public abstract String getMemberRole();

    public abstract int getMaxBorrowLimit();

    public abstract int getMaxLoanDays();

    public boolean canBorrow() {
        return activeLoanIds.size() < getMaxBorrowLimit();
    }

    public void registerLoan(String loanId) {
        if (!canBorrow()) {
            throw new BorrowLimitExceededException(
                String.format("Member '%s' (%s) reached max borrow limit of %d items.",
                        name, getMemberRole(), getMaxBorrowLimit())
            );
        }
        activeLoanIds.add(loanId);
    }

    public void closeLoan(String loanId) {
        activeLoanIds.remove(loanId);
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email.");
        }
        this.email = email.trim().toLowerCase();
    }

    public Set<String> getActiveLoanIds() {
        return Collections.unmodifiableSet(activeLoanIds);
    }

    @Override
    public String toString() {
        return String.format("[%-7s] %-8s | %-22s | %-26s | Active Loans: %d/%d",
                getMemberRole(), memberId, name, email, activeLoanIds.size(), getMaxBorrowLimit());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member member)) return false;
        return memberId.equals(member.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }
}
