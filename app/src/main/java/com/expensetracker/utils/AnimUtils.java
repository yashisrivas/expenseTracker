package com.expensetracker.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

/**
 * Premium micro-animation utilities for fintech-style UI.
 */
public class AnimUtils {

    /**
     * Slide-up + fade-in with configurable delay. Core building block.
     */
    public static void fadeSlideUp(View view, int delayMs) {
        view.setAlpha(0f);
        view.setTranslationY(80f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(delayMs)
                .setInterpolator(new DecelerateInterpolator(1.8f))
                .start();
    }

    /**
     * Staggered entrance — each view slides up 80ms after the previous.
     */
    public static void staggeredEntrance(View... views) {
        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                fadeSlideUp(views[i], i * 80);
            }
        }
    }

    /**
     * Staggered entrance with custom base delay.
     */
    public static void staggeredEntrance(int baseDelay, View... views) {
        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                fadeSlideUp(views[i], baseDelay + i * 100);
            }
        }
    }

    /**
     * Bouncy scale-in (great for FAB, icons, avatars).
     */
    public static void scaleIn(View view, int delayMs) {
        view.setScaleX(0f);
        view.setScaleY(0f);
        view.setAlpha(0f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(delayMs)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }

    /**
     * Animated number counter (₹0 → ₹5,250).
     */
    public static void counterAnimation(TextView tv, double target, String prefix) {
        if (target <= 0) {
            tv.setText(prefix + "0");
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) target);
        animator.setDuration(1500);
        animator.setInterpolator(new DecelerateInterpolator(2f));
        animator.addUpdateListener(anim -> {
            float val = (float) anim.getAnimatedValue();
            if (val >= 100000) {
                tv.setText(prefix + String.format("%.1fL", val / 100000));
            } else if (val >= 1000) {
                tv.setText(prefix + String.format("%.1fK", val / 1000));
            } else {
                tv.setText(prefix + String.format("%.0f", val));
            }
        });
        animator.setStartDelay(300);
        animator.start();
    }

    /**
     * Animated counter with full precision (for balance card).
     */
    public static void counterAnimationFull(TextView tv, double target, String prefix) {
        if (target <= 0) {
            tv.setText(prefix + "0.00");
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) target);
        animator.setDuration(1800);
        animator.setInterpolator(new DecelerateInterpolator(2.5f));
        animator.addUpdateListener(anim -> {
            float val = (float) anim.getAnimatedValue();
            tv.setText(String.format("%s%.2f", prefix, val));
        });
        animator.setStartDelay(200);
        animator.start();
    }

    /**
     * Subtle pulse animation for emphasis.
     */
    public static void pulse(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.08f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.08f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(400);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    /**
     * Shimmer-like breathing glow (repeating alpha pulse).
     */
    public static void breathe(View view) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.7f, 1f);
        anim.setDuration(2000);
        anim.setRepeatCount(ObjectAnimator.INFINITE);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.start();
    }

    /**
     * Press feedback scale animation (call on touch/click).
     */
    public static void pressEffect(View view) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() ->
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start()
                )
                .start();
    }

    /**
     * Slide-in from right (for horizontal scroll items).
     */
    public static void slideInRight(View view, int delayMs) {
        view.setAlpha(0f);
        view.setTranslationX(120f);
        view.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(500)
                .setStartDelay(delayMs)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
    }
}
