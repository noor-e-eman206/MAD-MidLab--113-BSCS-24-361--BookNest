package com.example.booknest.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.CornerPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.core.content.ContextCompat;

import com.example.booknest.R;

/**
 * A 3D open book that lies in the air and flips its pages one by one.
 * Every point of the book is described in 3D (x, y, z) and projected to the
 * screen with a simple perspective, so the cover and the page stacks have thickness.
 */
public class BookFlipView extends View {

    private static final int PAGE_COUNT = 5;      // pages that will flip
    private static final int SLICES = 18;         // slices used to draw one bending page
    private static final float PAGE_GAP = 0.5f;   // start delay between pages (in flips)
    private static final long FLIP_MS = 900;      // time for one full page flip
    private static final float BEND = 0.9f;       // how much the page tip lags behind
    private static final int LINES_PER_PAGE = 7;  // faint "text" lines on each page
    private static final float HALF_PI = (float) (Math.PI / 2);
    private static final float TILT = (float) Math.toRadians(52); // how far the book leans back

    private final float cosT = (float) Math.cos(TILT);
    private final float sinT = (float) Math.sin(TILT);

    private final Paint coverPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coverSidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stackEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pagePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    // Shape of the page being drawn: x and height (z) at each slice edge
    private final float[] xs = new float[SLICES + 1];
    private final float[] zs = new float[SLICES + 1];
    private final float[] angles = new float[SLICES];
    private final float[] pt = new float[2]; // result of project()

    private int paperColor;
    private float density;
    private float cx, cy, cameraDistance;
    private float pageW, pageH, margin, coverThick, stackMax;
    private float stackR, stackL; // thickness of the right and left page stacks
    private float progress = 0f;
    private ValueAnimator animator;

    public BookFlipView(Context context) {
        this(context, null);
    }

    public BookFlipView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        paperColor = ContextCompat.getColor(context, R.color.page_paper);
        int lineColor = ContextCompat.getColor(context, R.color.page_line);
        int coverColor = ContextCompat.getColor(context, R.color.book_cover);

        coverPaint.setColor(coverColor);
        coverSidePaint.setColor(shade(coverColor, 0.68f));
        stackEdgePaint.setColor(shade(paperColor, 0.82f));

        pagePaint.setStyle(Paint.Style.FILL_AND_STROKE);
        pagePaint.setStrokeWidth(1f); // hides thin gaps between slices

        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setColor(lineColor);
        outlinePaint.setStrokeWidth(density);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setColor(lineColor);
        linePaint.setStrokeWidth(density * 0.8f);

        spinePaint.setStyle(Paint.Style.STROKE);
        spinePaint.setColor(Color.argb(90, 0, 0, 0));
        spinePaint.setStrokeWidth(2 * density);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cx = w / 2f;               // the spine is in the middle
        cy = h * 0.64f;            // lower part of the view; lifted pages need room above
        cameraDistance = w * 3.2f; // smaller = stronger perspective
        pageW = w * 0.40f;
        pageH = pageW * 1.25f;
        margin = w * 0.03f;        // cover border around the pages
        coverThick = w * 0.035f;
        stackMax = w * 0.024f;
        coverPaint.setPathEffect(new CornerPathEffect(w * 0.025f)); // rounded cover corners
    }

    /** Starts the page flipping animation. */
    public void startFlipping() {
        stopFlipping();
        float total = (PAGE_COUNT - 1) * PAGE_GAP + 1f;
        animator = ValueAnimator.ofFloat(0f, total);
        animator.setDuration((long) (total * FLIP_MS));
        animator.setStartDelay(400);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public void stopFlipping() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopFlipping();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // The right stack gets thinner and the left stack thicker as pages flip over
        float flipped = 0f;
        for (int i = 0; i < PAGE_COUNT; i++) {
            flipped += Math.max(0f, Math.min(1f, progress - i * PAGE_GAP));
        }
        flipped /= PAGE_COUNT;
        stackR = stackMax * (1f - 0.6f * flipped);
        stackL = stackMax * (0.4f + 0.6f * flipped);

        drawCover(canvas);
        drawStackFront(canvas, 0f, pageW, stackR);   // front edge of the right stack
        drawStackFront(canvas, -pageW, 0f, stackL);  // front edge of the left stack

        // Two base pages: one resting on the right stack, one on the left stack
        computeGeometry(0f);
        drawPage(canvas);
        computeGeometry((float) Math.PI);
        drawPage(canvas);

        // Dark line along the spine
        float spineZ = Math.max(stackR, stackL);
        path.reset();
        pMove(0f, -pageH / 2f, spineZ);
        pLine(0f, pageH / 2f, spineZ);
        canvas.drawPath(path, spinePaint);

        // Pages still on the right: the earliest page is on top, so draw the last one first
        for (int i = PAGE_COUNT - 1; i >= 0; i--) {
            float theta = pageTheta(i);
            if (theta < HALF_PI) {
                drawFlippingPage(canvas, theta);
            }
        }
        // Pages already on the left: each new page lands on top of the previous one
        for (int i = 0; i < PAGE_COUNT; i++) {
            float theta = pageTheta(i);
            if (theta >= HALF_PI) {
                drawFlippingPage(canvas, theta);
            }
        }
    }

    /** Angle of page i: 0 = lying on the right, PI = lying on the left. */
    private float pageTheta(int index) {
        float p = progress - index * PAGE_GAP;
        p = Math.max(0f, Math.min(1f, p));
        p = p * p * (3f - 2f * p); // smooth start and end
        return p * (float) Math.PI;
    }

    // ---------- 3D helpers ----------

    /**
     * Turns a 3D point into a screen point (stored in pt).
     * x: to the right of the spine, y: down the page, z: up from the cover.
     * The book is leaned back by TILT, then perspective makes near things bigger.
     */
    private void project(float x, float y, float z) {
        float y2 = y * cosT - z * sinT;
        float z2 = y * sinT + z * cosT;
        float scale = cameraDistance / (cameraDistance - z2);
        pt[0] = cx + x * scale;
        pt[1] = cy + y2 * scale;
    }

    private void pMove(float x, float y, float z) {
        project(x, y, z);
        path.moveTo(pt[0], pt[1]);
    }

    private void pLine(float x, float y, float z) {
        project(x, y, z);
        path.lineTo(pt[0], pt[1]);
    }

    private int shade(int color, float factor) {
        return Color.rgb((int) (Color.red(color) * factor),
                (int) (Color.green(color) * factor),
                (int) (Color.blue(color) * factor));
    }

    // ---------- drawing the book ----------

    /** Cover: the visible front side (thickness) and the top face. */
    private void drawCover(Canvas canvas) {
        float hw = pageW + margin;
        float hh = pageH / 2f + margin;

        path.reset();
        pMove(-hw, hh, 0f);
        pLine(hw, hh, 0f);
        pLine(hw, hh, -coverThick);
        pLine(-hw, hh, -coverThick);
        path.close();
        canvas.drawPath(path, coverSidePaint);

        path.reset();
        pMove(-hw, -hh, 0f);
        pLine(hw, -hh, 0f);
        pLine(hw, hh, 0f);
        pLine(-hw, hh, 0f);
        path.close();
        canvas.drawPath(path, coverPaint);
    }

    /** Front edge of a stack of pages, with thin lines to show many sheets. */
    private void drawStackFront(Canvas canvas, float x0, float x1, float thick) {
        float y = pageH / 2f;
        path.reset();
        pMove(x0, y, 0f);
        pLine(x1, y, 0f);
        pLine(x1, y, thick);
        pLine(x0, y, thick);
        path.close();
        canvas.drawPath(path, stackEdgePaint);

        for (int j = 1; j <= 3; j++) {
            float z = thick * j / 4f;
            path.reset();
            pMove(x0, y, z);
            pLine(x1, y, z);
            canvas.drawPath(path, linePaint);
        }
    }

    /**
     * Works out the shape of a page turned by 'theta'. The tip lags behind the spine,
     * which makes the page bend. The page starts at the height of the stack it leaves.
     */
    private void computeGeometry(float theta) {
        float dx = pageW / SLICES;
        float lag = BEND * (float) Math.sin(theta);
        float x = 0f;
        float z = stackR + (stackL - stackR) * (theta / (float) Math.PI);
        xs[0] = x;
        zs[0] = z;
        for (int i = 1; i <= SLICES; i++) {
            float u = (i - 0.5f) / SLICES;
            float phi = theta - lag * u;
            angles[i - 1] = phi;
            x += dx * (float) Math.cos(phi);
            z += dx * (float) Math.sin(phi);
            xs[i] = x;
            zs[i] = z;
        }
    }

    private void drawFlippingPage(Canvas canvas, float theta) {
        computeGeometry(theta);
        drawShadow(canvas, theta);
        drawPage(canvas);
    }

    /** Soft shadow that a lifted page throws on the stack next to it. */
    private void drawShadow(Canvas canvas, float theta) {
        float strength = (float) Math.sin(theta);
        if (strength < 0.02f) return;

        boolean onRight = theta < HALF_PI;
        float zBase = onRight ? stackR : stackL;
        float tipX = xs[SLICES];
        float other = onRight ? tipX + pageW * 0.35f : tipX - pageW * 0.35f;

        float left = Math.max(-pageW, Math.min(tipX, other));
        float right = Math.min(pageW, Math.max(tipX, other));
        if (onRight) {
            left = Math.max(left, 0f);
        } else {
            right = Math.min(right, 0f);
        }
        if (right <= left) return;

        project(tipX, 0f, zBase);
        float screenTip = pt[0];
        project(other, 0f, zBase);
        float screenOther = pt[0];

        shadowPaint.setShader(new LinearGradient(screenTip, 0, screenOther, 0,
                Color.argb((int) (90 * strength), 0, 0, 0), Color.TRANSPARENT,
                Shader.TileMode.CLAMP));

        path.reset();
        pMove(left, -pageH / 2f, zBase);
        pLine(right, -pageH / 2f, zBase);
        pLine(right, pageH / 2f, zBase);
        pLine(left, pageH / 2f, zBase);
        path.close();
        canvas.drawPath(path, shadowPaint);
    }

    /** Draws the page from the geometry arrays: slices, outline and text lines. */
    private void drawPage(Canvas canvas) {
        float hh = pageH / 2f;

        // Paper slices, darker when a slice stands on edge
        for (int i = 0; i < SLICES; i++) {
            float light = 0.80f + 0.20f * Math.abs((float) Math.cos(angles[i]));
            pagePaint.setColor(shade(paperColor, light));

            path.reset();
            pMove(xs[i], -hh, zs[i]);
            pLine(xs[i + 1], -hh, zs[i + 1]);
            pLine(xs[i + 1], hh, zs[i + 1]);
            pLine(xs[i], hh, zs[i]);
            path.close();
            canvas.drawPath(path, pagePaint);
        }

        // Outline: top edge, tip, bottom edge
        path.reset();
        pMove(xs[0], -hh, zs[0]);
        for (int i = 1; i <= SLICES; i++) {
            pLine(xs[i], -hh, zs[i]);
        }
        for (int i = SLICES; i >= 0; i--) {
            pLine(xs[i], hh, zs[i]);
        }
        path.close();
        canvas.drawPath(path, outlinePaint);

        // Faint text lines that follow the bend
        for (int k = 1; k <= LINES_PER_PAGE; k++) {
            float y = (k / (LINES_PER_PAGE + 1f) - 0.5f) * pageH;
            path.reset();
            for (int i = 3; i <= SLICES - 2; i++) {
                if (i == 3) {
                    pMove(xs[i], y, zs[i]);
                } else {
                    pLine(xs[i], y, zs[i]);
                }
            }
            canvas.drawPath(path, linePaint);
        }
    }
}