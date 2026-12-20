package com.printxpress.app.util;

import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Small entrance animation for list and grid items. */
public final class AnimUtils {

    private static final int MAX_STAGGER_STEPS = 10;

    private AnimUtils() { }

    /** Fades, scales and slides the view in. Items further down the list start a little later. */
    public static void popIn(View view, int position) {
        float rise = 18 * view.getResources().getDisplayMetrics().density;
        view.animate().cancel();
        view.setAlpha(0f);
        view.setScaleX(0.88f);
        view.setScaleY(0.88f);
        view.setTranslationY(rise);
        view.animate()
                .alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(Math.min(position, MAX_STAGGER_STEPS) * 40L)
                .setDuration(340)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Puts a recycled view back to its normal state. */
    public static void reset(View view) {
        view.animate().cancel();
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setTranslationY(0f);
    }
}
