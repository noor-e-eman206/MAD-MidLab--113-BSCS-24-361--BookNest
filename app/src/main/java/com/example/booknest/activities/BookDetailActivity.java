package com.example.booknest.activities;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.booknest.R;
import com.example.booknest.models.Book;
import com.example.booknest.utils.IntentHelper;
import com.example.booknest.utils.NotificationHelper;
import com.google.android.material.button.MaterialButton;

/**
 * Shows every detail of one book (sent through intent extras) and offers
 * Reserve, Search Online and Share.
 */
public class BookDetailActivity extends BaseActivity {

    // Keys of the intent extras
    private static final String EXTRA_TITLE = "extra_title";
    private static final String EXTRA_AUTHOR = "extra_author";
    private static final String EXTRA_EDITION = "extra_edition";
    private static final String EXTRA_ISBN = "extra_isbn";
    private static final String EXTRA_SHELF = "extra_shelf";
    private static final String EXTRA_STATUS = "extra_status";
    private static final String EXTRA_ISSUED = "extra_issued";
    private static final String EXTRA_SUMMARY = "extra_summary";
    private static final String EXTRA_COVER = "extra_cover";

    // Key used to keep the "reserved" state when the screen rotates
    private static final String KEY_RESERVED = "reserved";

    private String title;
    private String author;
    private boolean issued;
    private boolean reserved;
    private MaterialButton btnReserve;

    // Asks the user for the notification permission (Android 13+) and reports the answer
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    this::finishReservation);

    /** Builds the explicit intent that opens this screen, with the book's data as extras. */
    public static Intent newIntent(Context context, Book book) {
        Intent intent = new Intent(context, BookDetailActivity.class);
        intent.putExtra(EXTRA_TITLE, book.getTitle());
        intent.putExtra(EXTRA_AUTHOR, book.getAuthor());
        intent.putExtra(EXTRA_EDITION, book.getEdition());
        intent.putExtra(EXTRA_ISBN, book.getIsbn());
        intent.putExtra(EXTRA_SHELF, book.getShelf());
        intent.putExtra(EXTRA_STATUS, book.getStatus());
        intent.putExtra(EXTRA_ISSUED, book.isIssued());
        intent.putExtra(EXTRA_SUMMARY, book.getSummary());
        intent.putExtra(EXTRA_COVER, book.getCoverResId());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        title = intent.getStringExtra(EXTRA_TITLE);
        author = intent.getStringExtra(EXTRA_AUTHOR);

        // Validation: if the book data is missing, close instead of crashing
        if (title == null || author == null) {
            Toast.makeText(this, R.string.toast_book_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        issued = intent.getBooleanExtra(EXTRA_ISSUED, false);
        reserved = savedInstanceState != null && savedInstanceState.getBoolean(KEY_RESERVED);

        setContentView(R.layout.activity_book_detail);
        setTitle(R.string.title_book_details);
        enableBackButton();

        showBookDetails(intent);

        btnReserve = findViewById(R.id.btnReserve);
        updateReserveButton();
        btnReserve.setOnClickListener(v -> onReserveClicked());
        findViewById(R.id.btnSearch).setOnClickListener(v -> searchOnline());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareBook());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_RESERVED, reserved);
    }

    /** Fills the screen with the data received in the intent extras. */
    private void showBookDetails(Intent intent) {
        ImageView ivCover = findViewById(R.id.ivCover);
        TextView tvStatus = findViewById(R.id.tvStatus);

        ivCover.setImageResource(intent.getIntExtra(EXTRA_COVER, 0));
        ((TextView) findViewById(R.id.tvTitle)).setText(title);
        ((TextView) findViewById(R.id.tvAuthor)).setText(author);
        ((TextView) findViewById(R.id.tvEdition)).setText(
                getString(R.string.detail_edition, intent.getStringExtra(EXTRA_EDITION)));
        ((TextView) findViewById(R.id.tvIsbn)).setText(
                getString(R.string.detail_isbn, intent.getStringExtra(EXTRA_ISBN)));
        ((TextView) findViewById(R.id.tvShelf)).setText(
                getString(R.string.detail_shelf, intent.getStringExtra(EXTRA_SHELF)));
        ((TextView) findViewById(R.id.tvSummary)).setText(intent.getStringExtra(EXTRA_SUMMARY));

        tvStatus.setText(intent.getStringExtra(EXTRA_STATUS));
        tvStatus.setBackgroundResource(issued
                ? R.drawable.bg_status_issued : R.drawable.bg_status_available);
    }

    /** Reserved books show a disabled "Reserved" button. */
    private void updateReserveButton() {
        btnReserve.setText(reserved ? R.string.btn_reserved : R.string.btn_reserve);
        btnReserve.setEnabled(!reserved);
    }

    private void onReserveClicked() {
        if (issued) {
            Toast.makeText(this, R.string.toast_cannot_reserve, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reserve_title)
                .setMessage(getString(R.string.dialog_reserve_message, title))
                .setPositiveButton(R.string.yes, (dialog, which) -> confirmReservation())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    /** On Android 13+ ask for the notification permission first; the answer comes back below. */
    private void confirmReservation() {
        if (NotificationHelper.hasPermission(this)) {
            finishReservation(true);
        } else {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /** The book is reserved either way; the notification is shown only if it is allowed. */
    private void finishReservation(boolean notificationsAllowed) {
        reserved = true;
        updateReserveButton();
        if (notificationsAllowed) {
            NotificationHelper.showReservedNotification(this, title);
        } else {
            Toast.makeText(this, R.string.toast_notification_denied, Toast.LENGTH_LONG).show();
        }
    }

    /** Implicit intent 1: open a Google Books search in a browser. */
    private void searchOnline() {
        String query = Uri.encode(title + " " + author);
        Uri uri = Uri.parse(getString(R.string.search_url) + query);
        IntentHelper.startSafely(this, new Intent(Intent.ACTION_VIEW, uri));
    }

    /** Implicit intent 2: share text with any app that accepts plain text. */
    private void shareBook() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, title, author));
        IntentHelper.startSafely(this,
                Intent.createChooser(send, getString(R.string.share_chooser_title)));
    }
}
