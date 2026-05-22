package com.library.model;

import java.util.Objects;

/**
 * Represents a catalog title with multiple physical copies.
 * Implements {@link Searchable} so it participates in polymorphic search operations.
 */
public class Book implements Searchable {

    private final String isbn;
    private String title;
    private String author;
    private String genre;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, String genre, int totalCopies) {
        if (totalCopies < 1) {
            throw new IllegalArgumentException("totalCopies must be at least 1");
        }
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    /** Decrements stock when a copy is borrowed. */
    public void borrowCopy() {
        if (!isAvailable()) {
            throw new IllegalStateException("No copies available for ISBN: " + isbn);
        }
        availableCopies--;
    }

    /** Increments stock when a copy is returned. */
    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies already in library for ISBN: " + isbn);
        }
        availableCopies++;
    }

    /**
     * Searchable contract: match title, author, ISBN, or genre.
     */
    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        String k = keyword.toLowerCase();
        return title.toLowerCase().contains(k)
                || author.toLowerCase().contains(k)
                || isbn.toLowerCase().contains(k)
                || genre.toLowerCase().contains(k);
    }

    @Override
    public String getDisplayLabel() {
        return String.format("%s by %s [%s] — %d/%d available",
                title, author, isbn, availableCopies, totalCopies);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book)) {
            return false;
        }
        Book book = (Book) o;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }
}
