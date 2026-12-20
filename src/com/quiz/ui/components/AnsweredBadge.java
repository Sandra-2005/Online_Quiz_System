package com.quiz.ui.components;

import com.quiz.model.QuizSession;
import com.quiz.patterns.observer.QuizEvent;
import com.quiz.patterns.observer.QuizObserver;
import com.quiz.ui.anim.Animator;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * The small pill in the play screen that shows how many questions have been
 * answered and the score so far.
 * <p>
 * It is an observer of the quiz session, so it redraws itself whenever an
 * answer is given, and it plays a short pop so the change is noticed.
 */
public class AnsweredBadge extends JPanel implements QuizObserver {

    private QuizSession session;
    private float pop;
    private Timer popTimer;

    public AnsweredBadge(QuizSession session) {
        setOpaque(false);
        setPreferredSize(new Dimension(215, 34));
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
        repaint();
    }

    @Override
    // Called by the session, not by the screen: this is the observer side.
    public void onQuizEvent(QuizSession session, QuizEvent event) {
        if (event == QuizEvent.ANSWERED) {
            playPop();
        }
        repaint();
    }

    private void playPop() {
        if (popTimer != null) {
            popTimer.stop();
        }
        popTimer = Animator.run(320, t -> {
            pop = (float) Math.sin(Math.PI * t) * 0.09f;
            repaint();
        }, () -> {
            pop = 0f;
            repaint();
        });
    }

    private String text() {
        if (session == null) {
            return "";
        }
        return session.getAnsweredCount() + " / " + session.getQuestionCount()
                + " answered  \u00b7  " + session.getLiveScore() + " pts";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float scale = 1f + pop;
        g2.translate(getWidth() / 2.0, getHeight() / 2.0);
        g2.scale(scale, scale);
        g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);

        g2.setPaint(new GradientPaint(0, 0, Theme.alpha(Color.WHITE, 14), 0, getHeight(),
                Theme.alpha(Theme.ACCENT, 26)));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.setColor(Theme.alpha(Theme.ACCENT, 120));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(12, java.awt.Font.BOLD));
        FontMetrics metrics = g2.getFontMetrics();
        String text = text();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(text, x, y);
        g2.dispose();
    }
}
