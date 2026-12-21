package com.example.booknest.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.booknest.R;
import com.example.booknest.activities.BookDetailActivity;
import com.example.booknest.adapters.BookAdapter;
import com.example.booknest.utils.BookRepository;

/**
 * Tab 1: all books as a scrolling list of cards.
 */
public class BooksFragment extends Fragment {

    public BooksFragment() {
        // Fragments need an empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_books, container, false);

        RecyclerView rvBooks = view.findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Explicit intent: tapping a card opens BookDetailActivity with the book's data
        rvBooks.setAdapter(new BookAdapter(BookRepository.getAllBooks(requireContext()),
                book -> startActivity(BookDetailActivity.newIntent(requireContext(), book))));
        return view;
    }
}
