package com.example.booknest.models;

/**
 * One library book. Plain data holder: it only stores values and returns them.
 */
public class Book {

    private final String title;
    private final String author;
    private final String category;
    private final String edition;
    private final String isbn;
    private final String shelf;
    private final String status;      // text shown to the user, e.g. "Available"
    private final boolean issued;     // true when the book is currently issued
    private final String summary;
    private final int coverResId;     // drawable resource id of the cover

    public Book(String title, String author, String category, String edition, String isbn,
                String shelf, String status, boolean issued, String summary, int coverResId) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.edition = edition;
        this.isbn = isbn;
        this.shelf = shelf;
        this.status = status;
        this.issued = issued;
        this.summary = summary;
        this.coverResId = coverResId;
    }

    public String getTitle() { return title; }

    public String getAuthor() { return author; }

    public String getCategory() { return category; }

    public String getEdition() { return edition; }

    public String getIsbn() { return isbn; }

    public String getShelf() { return shelf; }

    public String getStatus() { return status; }

    public boolean isIssued() { return issued; }

    public String getSummary() { return summary; }

    public int getCoverResId() { return coverResId; }
}
