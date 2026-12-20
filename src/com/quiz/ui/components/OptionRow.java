package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JToggleButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

/**
 * One answer option in the play screen: a lettered badge and the option text.
 * <p>
 * It is a toggle button, so the button group takes care of only one option
 * being selected at a time, and the class paints its own hover, press and
 * selected states.
 */
public class OptionRow extends JToggleButton {

    private final String badge;
    private final String text;
    private float hover;
    private float select;
    private float press;
    private Timer hoverTimer;
    private Timer selectTimer;
    private Timer pressTimer;

    public OptionRow(String badge, String text) {
        this.badge = badge;
        this.text = text;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(Theme.font(15, java.awt.Font.PLAIN));
        setForeground(Theme.TEXT);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(12, 14, 12, 16));
        setAlignmentX(LEFT_ALIGNMENT);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateHover(1f, 170);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateHover(0f, 220);
                animatePress(0f, 120);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                animatePress(1f, 80);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                animatePress(0f, 220);
            }
        });
        // The selection is animated, so the tick and the ring slide in.
        getModel().addChangeListener(e -> animateSelect(isSelected() ? 1f : 0f));
    }

    public float getHoverAmount() {
        return hover;
    }

    public float getSelectAmount() {
        return select;
    }

    private void animateHover(float target, int duration) {
        float from = hover;
        if (hoverTimer != null) {
            hoverTimer.stop();
        }
        hoverTimer = Animator.run(duration, t -> {
            hover = Easing.lerp(from, target, Easing.outCubic(t));
            repaint();
        }, () -> hover = target);
    }

    private void animateSelect(float target) {
        float from = select;
        if (selectTimer != null) {
            selectTimer.stop();
        }
        selectTimer = Animator.run(target > from ? 240 : 160, t -> {
            select = Easing.lerp(from, target, Easing.outCubic(t));
            repaint();
        }, () -> select = target);
    }

    private void animatePress(float target, int duration) {
        float from = press;
        if (pressTimer != null) {
            pressTimer.stop();
        }
        pressTimer = Animator.run(duration, t -> {
            press = Easing.lerp(from, target, Easing.outCubic(t));
            repaint();
        }, () -> press = target);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        Insets insets = getInsets();
        int width = insets.left + 32 + 14 + metrics.stringWidth(text) + insets.right;
        int height = insets.top + Math.max(30, metrics.getHeight()) + insets.bottom;
        return new Dimension(width, height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();

        g2.translate(press * 1.4f, 0);

        if (select > 0.01f) {
            g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(24 * select)));
            g2.fillRoundRect(-3, -2, width + 6, height + 4, 18, 18);
        }
        g2.setColor(select > 0.01f ? Theme.alpha(Theme.ACCENT, Math.round(30 + 26 * select))
                : Theme.alpha(Color.WHITE, 5 + Math.round(hover * 9)));
        g2.fillRoundRect(0, 0, width, height, 14, 14);
        g2.setColor(select > 0.01f ? Theme.mix(Theme.ACCENT, Theme.ACCENT_SOFT, select * 0.4f)
                : Theme.mix(Theme.BORDER, Theme.ACCENT, hover * 0.7f));
        g2.setStroke(new BasicStroke(1f + select * 1.1f));
        g2.drawRoundRect(0, 0, width - 1, height - 1, 14, 14);

        Insets insets = getInsets();
        float badgeScale = 1f + select * 0.1f + hover * 0.04f;
        int diameter = Math.round(28 * badgeScale);
        int badgeX = insets.left + (28 - diameter) / 2;
        int badgeY = (height - diameter) / 2;
        g2.setColor(select > 0.01f ? Theme.mix(Theme.ACCENT, Theme.ACCENT_SOFT, select * 0.5f)
                : Theme.alpha(Color.WHITE, 16 + Math.round(hover * 10)));
        g2.fillOval(badgeX, badgeY, diameter, diameter);
        g2.setColor(select > 0.5f ? Color.WHITE : Theme.MUTED);
        g2.setFont(Theme.font(Math.round(12 + select * 1.2f), java.awt.Font.BOLD));
        FontMetrics badgeMetrics = g2.getFontMetrics();
        int badgeTextX = badgeX + (diameter - badgeMetrics.stringWidth(badge)) / 2;
        int badgeTextY = badgeY + (diameter + badgeMetrics.getAscent() - badgeMetrics.getDescent()) / 2;
        g2.drawString(badge, badgeTextX, badgeTextY);

        g2.setFont(getFont());
        g2.setColor(select > 0.4f ? Theme.TEXT : Theme.mix(Theme.TEXT, Theme.MUTED, hover * 0.15f));
        FontMetrics metrics = g2.getFontMetrics();
        int textX = insets.left + 32 + 14;
        int textY = (height + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(text, textX, textY);

        if (select > 0.55f) {
            float drawn = Easing.outCubic((select - 0.55f) / 0.45f);
            g2.setColor(Theme.alpha(Theme.ACCENT_SOFT, Math.round(255 * drawn)));
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D mark = new Path2D.Float();
            float right = width - 18;
            float mid = height / 2f;
            mark.moveTo(right - 10, mid);
            mark.lineTo(right - 10 + 4 * Math.min(1f, drawn * 2), mid + 4 * Math.min(1f, drawn * 2));
            if (drawn > 0.5f) {
                float local = (drawn - 0.5f) * 2f;
                mark.lineTo(right - 6 + 8 * local, mid + 4 - 10 * local);
            }
            g2.draw(mark);
        }
        g2.dispose();
    }
}
