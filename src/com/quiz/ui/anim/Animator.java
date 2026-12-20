package com.quiz.ui.anim;

import javax.swing.Timer;

/**
 * Small helpers around {@link javax.swing.Timer}, so the rest of the program
 * can write an animation in one line.
 * <p>
 * Swing timers fire on the event dispatch thread, which means an animation
 * callback may safely touch components.
 */
public final class Animator {

    public interface Frame {
        void tick(float progress);
    }

    private Animator() {
    }

    public static Timer run(int durationMs, Frame frame, Runnable onDone) {
        long duration = Math.max(1L, durationMs) * 1000000L;
        long[] start = {0L};
        Timer timer = new Timer(15, null);
        timer.addActionListener(event -> {
            // The clock starts on the first tick, not when the timer is created.
            if (start[0] == 0L) {
                start[0] = System.nanoTime();
            }
            float progress = Math.min(1f, (System.nanoTime() - start[0]) / (float) duration);
            frame.tick(progress);
            if (progress >= 1f) {
                timer.stop();
                if (onDone != null) {
                    onDone.run();
                }
            }
        });
        timer.setCoalesce(true);
        timer.start();
        return timer;
    }

    public static Timer loop(int delayMs, Runnable frame) {
        Timer timer = new Timer(Math.max(5, delayMs), event -> frame.run());
        timer.setCoalesce(true);
        timer.start();
        return timer;
    }

    public static Timer delay(int delayMs, Runnable action) {
        Timer timer = new Timer(Math.max(1, delayMs), null);
        timer.setRepeats(false);
        timer.addActionListener(event -> action.run());
        timer.start();
        return timer;
    }
}
