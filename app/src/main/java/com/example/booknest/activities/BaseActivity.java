package com.example.booknest.activities;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.booknest.R;

/**
 * Common behaviour shared by all screens: the options menu (Library Rules, About, Exit)
 * and the back arrow. Every other activity extends this class, so the menu is written once.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Shows the back arrow in the action bar (used by the detail screens). */
    protected void enableBackButton() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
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
        int id = item.getItemId();
        if (id == android.R.id.home) { // the back arrow
            finish();
        } else if (id == R.id.action_library_rules) {
            showMessageDialog(R.string.dialog_rules_title, getString(R.string.library_rules));
        } else if (id == R.id.action_about) {
            showMessageDialog(R.string.dialog_about_title, getString(R.string.dialog_about_message));
        } else if (id == R.id.action_exit) {
            showExitDialog();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void showMessageDialog(int titleResId, String message) {
        new AlertDialog.Builder(this)
                .setTitle(titleResId)
                .setMessage(message)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    /** Asks for confirmation, then closes every screen of the app. */
    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_exit_title)
                .setMessage(R.string.dialog_exit_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> finishAffinity())
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
