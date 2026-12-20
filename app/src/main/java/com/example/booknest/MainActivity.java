package com.example.booknest;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.booknest.fragments.BooksFragment;
import com.example.booknest.fragments.CategoriesFragment;
import com.example.booknest.fragments.LibraryInfoFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Host activity: holds the bottom navigation bar and swaps the three tab fragments.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // When a tab is tapped, show its fragment and update the action bar title
        bottomNav.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            setTitle(item.getTitle());
            return true;
        });
        // Tapping the tab that is already open does nothing
        bottomNav.setOnItemReselectedListener(item -> { });

        // First start only: open the Books tab.
        // After a rotation Android restores the fragment and the selected tab by itself.
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_books);
        }
    }

    /** Replaces the fragment in the middle of the screen. */
    private void showFragment(int tabId) {
        Fragment fragment;
        if (tabId == R.id.nav_categories) {
            fragment = new CategoriesFragment();
        } else if (tabId == R.id.nav_library_info) {
            fragment = new LibraryInfoFragment();
        } else {
            fragment = new BooksFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}