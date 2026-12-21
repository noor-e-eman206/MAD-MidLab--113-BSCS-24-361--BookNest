package com.example.booknest.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.booknest.R;
import com.example.booknest.models.Book;

import java.util.List;

/**
 * Shows a list of books as cards. Used by BooksFragment and CategoryBooksActivity.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    /** The screen that owns the list decides what happens when a card is tapped. */
    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    private final List<Book> books;
    private final OnBookClickListener listener;

    public BookAdapter(List<Book> books, OnBookClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        holder.bind(books.get(position));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    /** Holds the views of one card so they are found only once. */
    class BookViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivCover;
        private final TextView tvTitle;
        private final TextView tvAuthor;
        private final TextView tvStatus;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }

        void bind(Book book) {
            ivCover.setImageResource(book.getCoverResId());
            tvTitle.setText(book.getTitle());
            tvAuthor.setText(book.getAuthor());
            tvStatus.setText(book.getStatus());
            // Green pill for Available, red pill for Issued
            tvStatus.setBackgroundResource(book.isIssued()
                    ? R.drawable.bg_status_issued : R.drawable.bg_status_available);
            itemView.setOnClickListener(v -> listener.onBookClick(book));
        }
    }
}
