package com.library.model;

/**
 * Student member with standard borrowing privileges (max 3 items, 14 days).
 */
public class StudentMember extends Member {
    private static final int MAX_BORROW_LIMIT = 3;
    private static final int MAX_LOAN_DAYS = 14;
    private final String department;

    public StudentMember(String memberId, String name, String email, String department) {
        super(memberId, name, email);
        this.department = (department == null || department.isBlank()) ? "General" : department.trim();
    }

    @Override
    public String getMemberRole() {
        return "STUDENT";
    }

    @Override
    public int getMaxBorrowLimit() {
        return MAX_BORROW_LIMIT;
    }

    @Override
    public int getMaxLoanDays() {
        return MAX_LOAN_DAYS;
    }

    public String getDepartment() {
        return department;
    }
}
