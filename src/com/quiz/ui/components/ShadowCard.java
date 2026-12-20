package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The rounded card used for almost every block in the interface: quiz rows,
 * the results card, the question card, the review rows.
 * <p>
 * The shadow is painted as a few rounded rectangles of low opacity under the
 * card, which is cheaper than a real blur and looks the same at this size.
 * A card can also be made interactive, in which case it lifts and its border
 * brightens under the mouse, and it can play an entrance animation.
 */
public class ShadowCard extends JPanel {

    private final int radius;
    private Color fillColor;
    private Color borderColor;
    private boolean interactive;
    private float hover;
    private float entrance = 1f;
    private int entranceDx;
    private int entranceDy;
    private Timer hoverTimer;
    private Timer entranceTimer;

    public ShadowCard() {
        this(Theme.CARD, 22);
    }

    public ShadowCard(Color fillColor, int radius) {
        super(new BorderLayout());
        this.fillColor = fillColor;
        this.radius = radius;
        this.borderColor = Theme.BORDER;
        setOpaque(false);
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    public void setFillColor(Color color) {
        this.fillColor = color;
        repaint();
    }

    public void setInteractive(boolean interactive) {
        if (this.interactive == interactive) {
            return;
        }
        this.interactive = interactive;
        if (!interactive) {
            return;
        }
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateHover(1f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateHover(0f);
            }
        });
    }

    public float getHoverAmount() {
        return hover;
    }

    private void animateHover(float target) {
        float from = hover;
        if (hoverTimer != null) {
            hoverTimer.stop();
        }
        hoverTimer = Animator.run(target > 0f ? 170 : 240, t -> {
            hover = Easing.lerp(from, target, Easing.outCubic(t));
            repaint();
        }, () -> hover = target);
    }

    public void playEntrance(int delayMs) {
        playEntrance(delayMs, 0, 14);
    }

    // Starts transparent and offset, then fades and slides into place.
    public void playEntrance(int delayMs, int dx, int dy) {
        entranceDx = dx;
        entranceDy = dy;
        entrance = 0f;
        repaint();
        if (entranceTimer != null) {
            entranceTimer.stop();
        }
        Animator.delay(delayMs, () -> entranceTimer = Animator.run(380, t -> {
            entrance = Easing.outCubic(t);
            repaint();
        }, () -> {
            entrance = 1f;
            repaint();
        }));
    }

    public boolean isEntranceDone() {
        return entrance >= 1f;
    }

    @Override
    public void paint(Graphics g) {
        if (entrance >= 1f && hover < 0.005f) {
            super.paint(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (entrance < 1f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.02f, entrance)));
            g2.translate(entranceDx * (1f - entrance), entranceDy * (1f - entrance));
        }
        if (hover > 0.005f) {
            g2.translate(0, -hover * 3f);
        }
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int width = getWidth();
        int height = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Seven rings of low opacity make the soft shadow under the card.
        for (int i = 7; i >= 1; i--) {
            int alpha = Math.round(9 + hover * 5f);
            g2.setColor(new Color(0, 0, 0, alpha));
            g2.fillRoundRect(i, i + 2, width - 2 * i, height - 2 * i, radius + i, radius + i);
        }

        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, width, height, radius, radius);

        Color line = hover > 0.005f ? Theme.mix(borderColor, Theme.ACCENT, hover * 0.9f) : borderColor;
        g2.setColor(line);
        g2.setStroke(new BasicStroke(1f + hover * 0.6f));
        g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}
