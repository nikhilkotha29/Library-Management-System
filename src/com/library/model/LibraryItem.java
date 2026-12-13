package com.library.model;

import com.library.exception.ItemNotAvailableException;
import java.util.Objects;

/**
 * Abstract base class representing any borrowable asset in the library.
 * Demonstrates Abstraction, Encapsulation, and Template behavior.
 */
public abstract class LibraryItem {
    private final String itemId;
    private String title;
    private final ItemCategory category;
    private int totalCopies;
    private int availableCopies;

    protected LibraryItem(String itemId, String title, ItemCategory category, int totalCopies) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be null or blank.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank.");
        }
        if (totalCopies < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        this.itemId = itemId.trim().toUpperCase();
        this.title = title.trim();
        this.category = Objects.requireNonNull(category, "Category cannot be null.");
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    /**
     * Subclasses define specific type labels (e.g., "Book", "Magazine").
     */
    public abstract String getItemType();

    /**
     * Subclasses define specific creator details (e.g., Author or Publisher).
     */
    public abstract String getCreatorDetails();

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void borrowCopy() {
        if (!isAvailable()) {
            throw new ItemNotAvailableException(
                String.format("No copies available for '%s' (ID: %s).", title, itemId)
            );
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException(
                String.format("All copies of '%s' (ID: %s) are already in inventory.", title, itemId)
            );
        }
        availableCopies++;
    }

    public void addCopies(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive.");
        }
        this.totalCopies += count;
        this.availableCopies += count;
    }

    public String getItemId() {
        return itemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank.");
        }
        this.title = title.trim();
    }

    public ItemCategory getCategory() {
        return category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-8s | %-30s | %-22s | Available: %d/%d",
                getItemType(), itemId, title, getCreatorDetails(), availableCopies, totalCopies);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LibraryItem that)) return false;
        return itemId.equals(that.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId);
    }
}
