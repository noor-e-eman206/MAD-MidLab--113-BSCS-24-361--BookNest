package com.example.booknest.utils;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.booknest.R;

/**
 * Starts implicit intents safely: if no app can handle them, show a Toast instead of crashing.
 */
public final class IntentHelper {

    private IntentHelper() {
        // Utility class: no objects needed
    }

    public static void startSafely(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.toast_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
