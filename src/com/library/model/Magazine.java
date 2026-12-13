package com.library.model;

/**
 * Represents a periodical magazine in the library catalog.
 */
public class Magazine extends LibraryItem {
    private final String publisher;
    private final int issueNumber;

    public Magazine(String itemId, String title, String publisher, int issueNumber, int totalCopies) {
        super(itemId, title, ItemCategory.PERIODICAL, totalCopies);
        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException("Publisher cannot be null or blank.");
        }
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be positive.");
        }
        this.publisher = publisher.trim();
        this.issueNumber = issueNumber;
    }

    @Override
    public String getItemType() {
        return "MAGAZINE";
    }

    @Override
    public String getCreatorDetails() {
        return String.format("%s (Issue #%d)", publisher, issueNumber);
    }

    public String getPublisher() {
        return publisher;
    }

    public int getIssueNumber() {
        return issueNumber;
    }
}
