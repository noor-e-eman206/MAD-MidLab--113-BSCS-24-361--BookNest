package com.example.booknest.utils;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.booknest.R;
import com.example.booknest.activities.MainActivity;

/**
 * Creates the notification channel and shows the "book reserved" notification.
 */
public final class NotificationHelper {

    private static final String CHANNEL_ID = "booknest_reservations";

    private NotificationHelper() {
        // Utility class: no objects needed
    }

    /** On Android 13+ the user must allow notifications; older versions always can. */
    public static boolean hasPermission(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Shows "<Title> reserved. Collect it within 2 days." (does nothing without permission). */
    @SuppressLint("MissingPermission") // permission is checked by hasPermission() just below
    public static void showReservedNotification(Context context, String bookTitle) {
        if (!hasPermission(context)) {
            return;
        }
        createChannel(context);

        // Tapping the notification opens the app
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String message = context.getString(R.string.notification_reserved, bookTitle);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_nav_books)
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        // A different id per notification, so reserving two books shows two notifications
        NotificationManagerCompat.from(context).notify((int) System.currentTimeMillis(), builder.build());
    }

    /** Channels exist only on Android 8+ (API 26); creating one twice is harmless. */
    private static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(context.getString(R.string.notification_channel_description));
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
