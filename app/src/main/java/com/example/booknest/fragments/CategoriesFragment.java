package com.example.booknest.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.booknest.R;
import com.example.booknest.activities.CategoryBooksActivity;
import com.example.booknest.adapters.CategoryAdapter;

import java.util.Arrays;

/**
 * Tab 2: the book categories in a 2-column grid.
 */
public class CategoriesFragment extends Fragment {

    private static final int GRID_COLUMNS = 2;

    public CategoriesFragment() {
        // Fragments need an empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_categories, container, false);

        RecyclerView rvCategories = view.findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), GRID_COLUMNS));
        rvCategories.setAdapter(new CategoryAdapter(
                Arrays.asList(getResources().getStringArray(R.array.category_names)),
                this::openCategory));
        return view;
    }

    /** Explicit intent: the chosen category name travels to the next screen as an extra. */
    private void openCategory(String categoryName) {
        Intent intent = new Intent(requireContext(), CategoryBooksActivity.class);
        intent.putExtra(CategoryBooksActivity.EXTRA_CATEGORY, categoryName);
        startActivity(intent);
    }
}
