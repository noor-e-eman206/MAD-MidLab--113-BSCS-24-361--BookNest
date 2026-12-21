package com.example.booknest.activities;

import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Common behaviour shared by all screens that have an action bar.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Shows the back arrow in the action bar (used by the detail screens). */
    protected void enableBackButton() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }


    /** Runs every time a layout is set, so every screen gets the system-bar fix. */
    @Override
    public void onContentChanged() {
        super.onContentChanged();
        keepContentInsideSystemBars();
    }

    /**
     * Android 15+ draws the screen under the system bars. This moves the content out from
     * under the action bar (top) and the navigation bar (bottom) so nothing is hidden.
     */
    private void keepContentInsideSystemBars() {
        View content = findViewById(android.R.id.content);
        View actionBar = findViewById(androidx.appcompat.R.id.action_bar_container);
        if (content == null || actionBar == null) {
            return;
        }
        content.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (actionBar.getHeight() == 0) {
                            return; // not laid out yet, wait for the next pass
                        }
                        content.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                        int[] contentPos = new int[2];
                        int[] barPos = new int[2];
                        content.getLocationInWindow(contentPos);
                        actionBar.getLocationInWindow(barPos);

                        // Pixels of the content hidden behind the action bar
                        int overlapTop = Math.max(0,
                                barPos[1] + actionBar.getHeight() - contentPos[1]);

                        // Pixels of the content hidden behind the navigation bar
                        int overlapBottom = 0;
                        WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(content);
                        if (shouldAvoidNavigationBar() && insets != null) {
                            int navBarHeight = insets
                                    .getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                            int visibleBottom = content.getRootView().getHeight() - navBarHeight;
                            overlapBottom = Math.max(0,
                                    contentPos[1] + content.getHeight() - visibleBottom);
                        }

                        content.setPadding(content.getPaddingLeft(),
                                content.getPaddingTop() + overlapTop,
                                content.getPaddingRight(),
                                content.getPaddingBottom() + overlapBottom);
                    }
                });
    }

    /** Screens with their own bottom bar (MainActivity) return false so it is not padded twice. */
    protected boolean shouldAvoidNavigationBar() {
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { // the back arrow
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
