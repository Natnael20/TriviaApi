package com.example.Cortex.components.core;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.core.content.ContextCompat;

import com.example.Cortex.Enum.Event;
import com.example.Cortex.R;
import com.example.Cortex.manager.EdgeLightningManager;

/**
 * Draws TWO moving glowing segments along the view's edges.
 * @author Natnael Yonas Weldetensae
 */
public class EdgeLightningView extends View {

    private static final float INTENSITY_NEUTRAL = 0.6f;
    private static final float INTENSITY_STRONG  = 1.0f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int glowColor;
    private float intensity = INTENSITY_STRONG;
    private float position = 0f;     /** 0..1 — position of the first segment. The second is +0.5 ahead. */

    private ValueAnimator moveAnimator;

    public EdgeLightningView(Context context) {
        super(context);
        init();
    }

    public EdgeLightningView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EdgeLightningView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public int getGlowColor() {
        return glowColor;
    }

    public void setGlowColor(int color) {
        this.glowColor = color;
        invalidate();
    }

    public float getIntensity() {
        return intensity;
    }

    public void setIntensity(float intensity) {
        this.intensity = Math.max(0f, Math.min(1f, intensity));
        invalidate();
    }

    /**
     * Initializes the view paint, drawing behavior, and animation state.
     */
    private void init() {
        paint.setStyle(Paint.Style.STROKE);
        setWillNotDraw(false);

        setGlowColor(ContextCompat.getColor(getContext(), R.color.accent));

        startMoving();
    }

    /**
     * Updates the border glow for the current quiz event.
     * @param event the event that determines the glow color and intensity
     */
    public void setState(Event event) {
        boolean enabled = EdgeLightningManager.getInstance(getContext()).isEnabled();

        if (!enabled) {
            setVisibility(GONE);
            return;
        }

        setVisibility(VISIBLE);

        switch (event) {
            case NEUTRAL:
                setGlowColor(ContextCompat.getColor(getContext(), R.color.accent));
                setIntensity(INTENSITY_NEUTRAL);
                break;
                
            case NEW_QUESTION:
                setGlowColor(ContextCompat.getColor(getContext(), R.color.accent));
                setIntensity(INTENSITY_NEUTRAL);
                break;

            case CORRECT:
                setGlowColor(ContextCompat.getColor(getContext(), R.color.success));
                setIntensity(INTENSITY_STRONG);
                break;

            case WRONG:
                setGlowColor(ContextCompat.getColor(getContext(), R.color.error));
                setIntensity(INTENSITY_STRONG);
                break;

            case TIME_UP:
                setGlowColor(ContextCompat.getColor(getContext(), R.color.error));
                setIntensity(INTENSITY_STRONG);
                break;
        }

        invalidate();
    }

    /**
     * Starts the continuous animation that moves 
     * both glowing segments around the border.
     */
    private void startMoving() {
        if (moveAnimator != null)
            moveAnimator.cancel();

        moveAnimator = ValueAnimator.ofFloat(0f, 1f);
        moveAnimator.setDuration(5000);
        moveAnimator.setRepeatCount(ValueAnimator.INFINITE);
        moveAnimator.setInterpolator(new LinearInterpolator());
        moveAnimator.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        moveAnimator.start();
    }

    /**
     * Releases the animation when the view is detached from the window.
     */
    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (moveAnimator != null) {
            moveAnimator.cancel();
            moveAnimator = null;
        }
    }

    /**
     * Draws the moving lightning border and 
     * the faint base glow for the current view size.
     * @param canvas the canvas on which to draw the border effect
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0)
            return;

        drawSegment(canvas, position, width, height);
        drawSegment(canvas, (position + 0.5f) % 1f, width, height);

        paint.setStrokeWidth(dp(1));
        paint.setColor(Color.argb(
                (int) (255 * getIntensity() * 0.15f),
                Color.red(getGlowColor()), Color.green(getGlowColor()), Color.blue(getGlowColor())));
        canvas.drawRect(0, 0, width, height, paint);
    }

    /**
     * Draws a single glowing lightning segment along the border perimeter.
     *
     * @param canvas the canvas to draw on
     * @param startP the normalized start position of the segment around the perimeter
     * @param width the current width of the view
     * @param height the current height of the view
     */
    private void drawSegment(Canvas canvas, float startP, float width, float height) {
        float perimeter = 2 * (width + height);
        float segmentLength = perimeter * 0.25f;
        int steps = 80;

        paint.setStrokeWidth(dp(2));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(getGlowColor());
        paint.setAlpha((int) (255 * getIntensity()));

        float prevX = -1, prevY = -1;

        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            float p = (startP + t * (segmentLength / perimeter)) % 1f;

            float[] xy = pointOnPerimeter(p, width, height);
            float cx = xy[0];
            float cy = xy[1];

            if (i > 0) {
                canvas.drawLine(prevX, prevY, cx, cy, paint);
            }
            prevX = cx;
            prevY = cy;
        }
    }

    /**
     * Converts a normalized position around the perimeter 
     * into the corresponding x/y point.
     *
     * @param position the normalized perimeter position from 0 to 1
     * @param width the width of the view
     * @param height the height of the view
     * @return a two-element array containing the x and y coordinates on the perimeter
     */
    private float[] pointOnPerimeter(float position, float width, float height) {
        float perimeter = 2 * (width + height);
        float distance = position * perimeter;

        if (distance < width)
            return new float[] { distance, 0 };
        distance -= width;
        if (distance < height)
            return new float[] { width, distance };
        distance -= height;
        if (distance < width)
            return new float[] { width - distance, height };
        distance -= width;
        return new float[] { 0, height - distance };
    }

    /**
     * Converts a density-independent pixel value 
     * to actual pixels for the current display.
     *
     * @param value the value in dp units
     * @return the equivalent value in pixels
     */
    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}