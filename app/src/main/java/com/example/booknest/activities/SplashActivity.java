package com.example.booknest.activities;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.booknest.MainActivity;
import com.example.booknest.R;
import com.example.booknest.views.BookFlipView;

/**
 * Welcome screen: a book lying in the air like on a table, with its pages
 * flipping, and a quote below. After a few seconds MainActivity opens.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION = 4500; // total time on screen (ms)

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable openMainRunnable;
    private ObjectAnimator floatAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        BookFlipView bookFlipView = findViewById(R.id.bookFlipView);
        TextView tvQuote = findViewById(R.id.tvQuote);
        final float density = getResources().getDisplayMetrics().density;

        // Quote fades in slowly
        tvQuote.setAlpha(0f);
        tvQuote.animate().alpha(1f).setStartDelay(800).setDuration(1200).start();



        // Gentle floating up and down
        floatAnimator = ObjectAnimator.ofFloat(bookFlipView, View.TRANSLATION_Y, 0f, -12 * density);
        floatAnimator.setDuration(1400);
        floatAnimator.setRepeatCount(ValueAnimator.INFINITE);
        floatAnimator.setRepeatMode(ValueAnimator.REVERSE);
        floatAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnimator.start();

        bookFlipView.startFlipping();

        // After the animation, open the main screen
        openMainRunnable = () -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        };
        handler.postDelayed(openMainRunnable, SPLASH_DURATION);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(openMainRunnable); // stop the timer if the screen closes early
        if (floatAnimator != null) {
            floatAnimator.cancel(); // stop the endless floating animation
        }
    }
}