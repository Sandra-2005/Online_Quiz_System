package com.quiz.ui.anim;

/**
 * Easing curves used by the animations. Each one takes a progress value
 * between 0 and 1 and returns a value that starts and ends at 0 and 1 but
 * moves at a different speed in between, which is what makes a movement look
 * natural instead of mechanical.
 */
public final class Easing {

    private Easing() {
    }

    public static float clamp(float t) {
        if (t < 0f) {
            return 0f;
        }
        if (t > 1f) {
            return 1f;
        }
        return t;
    }

    public static float lerp(float from, float to, float t) {
        return from + (to - from) * clamp(t);
    }

    public static float outCubic(float t) {
        float p = 1f - clamp(t);
        return 1f - p * p * p;
    }

    public static float inOutCubic(float t) {
        float p = clamp(t);
        if (p < 0.5f) {
            return 4f * p * p * p;
        }
        float q = -2f * p + 2f;
        return 1f - (q * q * q) / 2f;
    }

    public static float outQuint(float t) {
        float p = 1f - clamp(t);
        return 1f - p * p * p * p * p;
    }

    public static float outBack(float t) {
        float p = clamp(t) - 1f;
        return 1f + 2.70158f * p * p * p + 1.70158f * p * p;
    }

    public static float smooth(float t) {
        float p = clamp(t);
        return p * p * (3f - 2f * p);
    }
}
