package com.quiz.ui.components;

import com.quiz.model.Question;
import com.quiz.model.QuizSession;
import com.quiz.patterns.observer.QuizEvent;
import com.quiz.patterns.observer.QuizObserver;
import com.quiz.ui.anim.Animator;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * The progress bar in the play screen: one segment per question, filled when
 * that question has been answered, with a soft pulse around the current one.
 * <p>
 * Like the answered badge it is an observer of the session, so it follows the
 * answers without the play screen having to tell it anything. The fill values
 * move towards their targets a little on every frame, which is why a segment
 * grows instead of jumping.
 */
public class SegmentedProgress extends JPanel implements QuizObserver {

    private QuizSession session;
    private float[] fill = new float[0];
    private float[] target = new float[0];
    private Timer fillTimer;
    private Timer pulseTimer;
    private float phase;

    public SegmentedProgress(QuizSession session) {
        setOpaque(false);
        setPreferredSize(new Dimension(260, 10));
        attach(session);
    }

    public void attach(QuizSession session) {
        if (this.session != null) {
            this.session.removeObserver(this);
        }
        this.session = session;
        if (session != null) {
            session.addObserver(this);
        }
        syncTargets(true);
        repaint();
    }

    private void syncTargets(boolean instant) {
        int count = session == null ? 0 : session.getQuestionCount();
        if (fill.length != count) {
            float[] old = fill;
            fill = new float[count];
            target = new float[count];
            for (int i = 0; i < Math.min(old.length, count); i++) {
                fill[i] = old[i];
            }
        }
        for (int i = 0; i < count; i++) {
            Question question = session.getQuiz().getQuestion(i);
            target[i] = session.isAnswered(question) ? 1f : 0f;
            if (instant) {
                fill[i] = target[i];
            }
        }
        startFillTimer();
    }

    private void startFillTimer() {
        boolean moving = false;
        for (int i = 0; i < fill.length; i++) {
            if (Math.abs(target[i] - fill[i]) > 0.004f) {
                moving = true;
                break;
            }
        }
        if (!moving) {
            return;
        }
        if (fillTimer != null) {
            return;
        }
        fillTimer = Animator.loop(16, () -> {
            boolean still = false;
            for (int i = 0; i < fill.length; i++) {
                float delta = target[i] - fill[i];
                if (Math.abs(delta) > 0.004f) {
                    // Ease towards the target instead of snapping to it.
                    fill[i] += delta * 0.2f;
                    still = true;
                } else {
                    fill[i] = target[i];
                }
            }
            repaint();
            if (!still) {
                fillTimer.stop();
                fillTimer = null;
            }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (pulseTimer == null) {
            pulseTimer = Animator.loop(40, () -> {
                phase += 0.12f;
                if (phase > (float) (Math.PI * 2)) {
                    phase -= (float) (Math.PI * 2);
                }
                repaint();
            });
        }
    }

    @Override
    public void removeNotify() {
        if (pulseTimer != null) {
            pulseTimer.stop();
            pulseTimer = null;
        }
        if (fillTimer != null) {
            fillTimer.stop();
            fillTimer = null;
        }
        super.removeNotify();
    }

    @Override
    public void onQuizEvent(QuizSession session, QuizEvent event) {
        syncTargets(false);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (session == null || fill.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int count = fill.length;
        int gap = 5;
        int width = getWidth();
        int height = getHeight();
        double segmentWidth = (width - (double) gap * (count - 1)) / count;
        int current = session.getCurrentIndex();

        for (int i = 0; i < count; i++) {
            int x = (int) Math.round(i * (segmentWidth + gap));
            int w = Math.max(3, (int) Math.round(segmentWidth));

            g2.setColor(Theme.alpha(Color.WHITE, 26));
            g2.fillRoundRect(x, 0, w, height, height, height);

            float value = fill[i];
            if (value > 0.01f) {
                int filled = Math.max(3, Math.round(w * Math.min(1f, value)));
                g2.setPaint(new GradientPaint(x, 0, Theme.ACCENT, x + w, height, Theme.ACCENT_SOFT));
                g2.fillRoundRect(x, 0, filled, height, height, height);
            }

            if (i == current) {
                int alpha = Math.round(70 + 70 * (float) ((Math.sin(phase) + 1) / 2));
                g2.setColor(Theme.alpha(Theme.ACCENT_SOFT, alpha));
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(x - 1, -1, w + 1, height + 1, height + 2, height + 2);
            }
        }
        g2.dispose();
    }
}
