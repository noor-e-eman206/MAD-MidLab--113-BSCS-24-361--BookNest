package com.example.booknest.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.booknest.R;
import com.example.booknest.adapters.BookAdapter;
import com.example.booknest.utils.BookRepository;

/**
 * Shows only the books of the category that was sent in the intent extra.
 */
public class CategoryBooksActivity extends BaseActivity {

    public static final String EXTRA_CATEGORY = "extra_category";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Validation: without a category there is nothing to show, so close instead of crashing
        String category = getIntent().getStringExtra(EXTRA_CATEGORY);
        if (category == null || category.isEmpty()) {
            Toast.makeText(this, R.string.toast_category_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_category_books);
        setTitle(category);
        enableBackButton();

        RecyclerView rvCategoryBooks = findViewById(R.id.rvCategoryBooks);
        rvCategoryBooks.setLayoutManager(new LinearLayoutManager(this));
        rvCategoryBooks.setAdapter(new BookAdapter(
                BookRepository.getBooksByCategory(this, category),
                book -> startActivity(BookDetailActivity.newIntent(this, book))));
    }
}
