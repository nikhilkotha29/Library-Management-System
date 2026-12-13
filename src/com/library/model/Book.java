package com.library.model;

/**
 * Represents a physical book in the library catalog.
 */
public class Book extends LibraryItem {
    private final String author;
    private final String isbn;

    public Book(String itemId, String title, String author, String isbn, ItemCategory category, int totalCopies) {
        super(itemId, title, category, totalCopies);
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be null or blank.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN cannot be null or blank.");
        }
        this.author = author.trim();
        this.isbn = isbn.trim();
    }

    @Override
    public String getItemType() {
        return "BOOK";
    }

    @Override
    public String getCreatorDetails() {
        return "Author: " + author;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }
}
