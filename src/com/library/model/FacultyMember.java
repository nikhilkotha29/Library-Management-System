package com.library.model;

/**
 * Faculty member with extended borrowing privileges (max 6 items, 30 days).
 */
public class FacultyMember extends Member {
    private static final int MAX_BORROW_LIMIT = 6;
    private static final int MAX_LOAN_DAYS = 30;
    private final String facultyTitle;

    public FacultyMember(String memberId, String name, String email, String facultyTitle) {
        super(memberId, name, email);
        this.facultyTitle = (facultyTitle == null || facultyTitle.isBlank()) ? "Professor" : facultyTitle.trim();
    }

    @Override
    public String getMemberRole() {
        return "FACULTY";
    }

    @Override
    public int getMaxBorrowLimit() {
        return MAX_BORROW_LIMIT;
    }

    @Override
    public int getMaxLoanDays() {
        return MAX_LOAN_DAYS;
    }

    public String getFacultyTitle() {
        return facultyTitle;
    }
}
