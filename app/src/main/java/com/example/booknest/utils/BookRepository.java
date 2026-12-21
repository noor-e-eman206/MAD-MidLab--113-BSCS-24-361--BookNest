package com.example.booknest.utils;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;

import com.example.booknest.R;
import com.example.booknest.models.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds Book objects from the string-array resources, so no book text is hard-coded in Java.
 */
public final class BookRepository {

    private BookRepository() {
        // Utility class: no objects needed
    }

    /** Returns all books in the order they appear in the arrays. */
    public static List<Book> getAllBooks(Context context) {
        Resources res = context.getResources();
        String[] titles = res.getStringArray(R.array.book_titles);
        String[] authors = res.getStringArray(R.array.book_authors);
        String[] categories = res.getStringArray(R.array.book_categories);
        String[] editions = res.getStringArray(R.array.book_editions);
        String[] isbns = res.getStringArray(R.array.book_isbns);
        String[] shelves = res.getStringArray(R.array.book_shelves);
        String[] statuses = res.getStringArray(R.array.book_status);
        String[] summaries = res.getStringArray(R.array.book_summaries);
        TypedArray covers = res.obtainTypedArray(R.array.book_covers);

        String issuedLabel = context.getString(R.string.status_issued);
        List<Book> books = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            boolean issued = statuses[i].equals(issuedLabel);
            books.add(new Book(titles[i], authors[i], categories[i], editions[i], isbns[i],
                    shelves[i], statuses[i], issued, summaries[i], covers.getResourceId(i, 0)));
        }
        covers.recycle(); // TypedArray must always be recycled
        return books;
    }

    /** Returns only the books that belong to the given category name. */
    public static List<Book> getBooksByCategory(Context context, String category) {
        List<Book> result = new ArrayList<>();
        for (Book book : getAllBooks(context)) {
            if (book.getCategory().equals(category)) {
                result.add(book);
            }
        }
        return result;
    }
}
