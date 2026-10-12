package com.example.Cortex.util;

import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

/**
 * Animation helpers.
 * @author Natnael Yonas Weldetensae
 */
public class AnimationUtils {

    private static final long COUNT_DURATION_MS = 400L;

    /**
     * Animates a count-up (or down) in the given TextView, 
     * appending an optional suffix.
     *
     * @param textView the TextView to update each frame
     * @param from     the starting value
     * @param to       the ending value
     * @param suffix   string appended to each value (pass "" for none)
     */
    public static void animateCount(TextView textView, int from, int to, String suffix) {
        ValueAnimator animator = ValueAnimator.ofInt(from, to);
        animator.setDuration(COUNT_DURATION_MS);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a ->
            textView.setText(a.getAnimatedValue() + suffix));
        animator.start();
    }
}