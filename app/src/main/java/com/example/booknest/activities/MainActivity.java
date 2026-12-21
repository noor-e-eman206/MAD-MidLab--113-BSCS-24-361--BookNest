package com.example.booknest.activities;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.booknest.R;
import com.example.booknest.fragments.BooksFragment;
import com.example.booknest.fragments.CategoriesFragment;
import com.example.booknest.fragments.LibraryInfoFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Host screen: shows one of three fragments, chosen with the bottom navigation bar.
 */
public class MainActivity extends BaseActivity {

    private static final String KEY_SELECTED_TAB = "selected_tab";

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            setTitle(item.getTitle());
            return true;
        });
        // Tapping the already selected tab does nothing (avoids reloading the same fragment)
        bottomNav.setOnItemReselectedListener(item -> { });

        if (savedInstanceState == null) {
            // First start: show the Books tab. The fragment is loaded directly because Books is
            // already the selected tab, so selecting it again would not call the listener.
            bottomNav.getMenu().findItem(R.id.nav_books).setChecked(true);
            showFragment(R.id.nav_books);
            setTitle(R.string.tab_books);
        } else {
            // After rotation Android has already restored the fragment, so only the
            // highlighted tab and the action bar title need to be restored.
            int selectedTab = savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_books);
            bottomNav.getMenu().findItem(selectedTab).setChecked(true);
            setTitle(bottomNav.getMenu().findItem(selectedTab).getTitle());
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, bottomNav.getSelectedItemId());
    }

    /** The bottom navigation bar already avoids the system navigation bar itself. */
    @Override
    protected boolean shouldAvoidNavigationBar() {
        return false;
    }

    /** Replaces the fragment in the container with the one that matches the tapped tab. */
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