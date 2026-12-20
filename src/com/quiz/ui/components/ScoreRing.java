package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/**
 * The animated percentage ring on the result screen. The arc sweeps from zero
 * to the real score, the number in the middle counts up with it, and the ring
 * gives one soft pulse when the sweep finishes.
 */
public class ScoreRing extends JPanel {

    private final int target;
    private final boolean passed;
    private float sweep;
    private float glow;
    private Timer sweepTimer;
    private Timer pulseTimer;

    public ScoreRing(int percentage, boolean passed) {
        this.target = Math.max(0, Math.min(100, percentage));
        this.passed = passed;
        setOpaque(false);
        setPreferredSize(new Dimension(210, 210));
        setMaximumSize(new Dimension(210, 210));
        setMinimumSize(new Dimension(210, 210));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        sweep = 0f;
        if (sweepTimer != null) {
            sweepTimer.stop();
        }
        sweepTimer = Animator.run(1250, t -> {
            sweep = Easing.outQuint(t);
            repaint();
        }, this::startPulse);
    }

    private void startPulse() {
        if (pulseTimer != null) {
            pulseTimer.stop();
        }
        pulseTimer = Animator.run(900, t -> {
            glow = (float) Math.sin(Math.PI * t);
            repaint();
        }, () -> {
            glow = 0f;
            repaint();
        });
    }

    @Override
    public void removeNotify() {
        if (sweepTimer != null) {
            sweepTimer.stop();
        }
        if (pulseTimer != null) {
            pulseTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight());
        float scale = 1f + glow * 0.03f;
        g2.translate(getWidth() / 2.0, getHeight() / 2.0);
        g2.scale(scale, scale);
        g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);

        int inset = 16;
        int diameter = size - inset * 2;
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        Color start = passed ? Theme.ACCENT_SOFT : Theme.DANGER;
        Color end = passed ? Theme.SUCCESS : Theme.brighten(Theme.DANGER, 0.2f);

        g2.setStroke(new BasicStroke(13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.alpha(Color.WHITE, 16));
        g2.draw(new Arc2D.Double(x, y, diameter, diameter, 90, -360, Arc2D.OPEN));

        for (int i = 0; i < 60; i++) {
            double angle = Math.toRadians(90 - i * 6);
            double outer = diameter / 2.0 + 11;
            double inner = outer - (i % 5 == 0 ? 6 : 3);
            double cx = x + diameter / 2.0;
            double cy = y + diameter / 2.0;
            g2.setColor(Theme.alpha(Color.WHITE, i % 5 == 0 ? 34 : 18));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawLine((int) Math.round(cx + Math.cos(angle) * inner), (int) Math.round(cy - Math.sin(angle) * inner),
                    (int) Math.round(cx + Math.cos(angle) * outer), (int) Math.round(cy - Math.sin(angle) * outer));
        }

        // 360 degrees for 100%, multiplied by the current sweep.
        float degrees = 3.6f * target * sweep;
        if (degrees > 0.5f) {
            g2.setStroke(new BasicStroke(22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.alpha(passed ? Theme.SUCCESS : Theme.DANGER, Math.round(26 + glow * 40)));
            g2.draw(new Arc2D.Double(x, y, diameter, diameter, 90, -degrees, Arc2D.OPEN));

            g2.setStroke(new BasicStroke(13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setPaint(new GradientPaint(x, y, start, x + diameter, y + diameter, end));
            g2.draw(new Arc2D.Double(x, y, diameter, diameter, 90, -degrees, Arc2D.OPEN));

            double tipAngle = Math.toRadians(90 - degrees);
            double radius = diameter / 2.0;
            double cx = x + radius + Math.cos(tipAngle) * radius;
            double cy = y + radius - Math.sin(tipAngle) * radius;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(cx - 3.5, cy - 3.5, 7, 7));
        }

        String value = Math.round(target * sweep) + "%";
        g2.setFont(Theme.font(34, java.awt.Font.BOLD));
        FontMetrics metrics = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        g2.drawString(value, (getWidth() - metrics.stringWidth(value)) / 2,
                getHeight() / 2 + metrics.getAscent() / 2 - 6);

        String caption = passed ? "PASSED" : "KEEP GOING";
        g2.setFont(Theme.font(11, java.awt.Font.BOLD));
        FontMetrics captionMetrics = g2.getFontMetrics();
        g2.setColor(passed ? Theme.SUCCESS : Theme.DANGER);
        g2.drawString(caption, (getWidth() - captionMetrics.stringWidth(caption)) / 2, getHeight() / 2 + 26);
        g2.dispose();
    }
}
