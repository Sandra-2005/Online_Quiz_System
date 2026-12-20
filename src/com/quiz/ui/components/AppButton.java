package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * A flat, rounded button drawn by hand, in three styles: primary (accent),
 * success (green) and ghost (outline only).
 * <p>
 * The class keeps three animated values (hover, press, ripple) and paints from
 * them, which is why a click feels like a physical press rather than an
 * instant colour change.
 */
public class AppButton extends JButton {

    public enum Style {
        PRIMARY, SUCCESS, GHOST
    }

    private final Style style;
    private float hover;
    private float press;
    private float ripple = 1f;
    private int rippleX;
    private int rippleY;
    private Timer hoverTimer;
    private Timer pressTimer;
    private Timer rippleTimer;

    public AppButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.font(14, java.awt.Font.BOLD));
        setForeground(style == Style.GHOST ? Theme.TEXT : Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 22, 11, 22));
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
                if (isEnabled()) {
                    animatePress(1f, 80);
                    startRipple(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                animatePress(0f, 240);
            }
        });
    }

    public void makeCompact() {
        setFont(Theme.font(12, java.awt.Font.BOLD));
        setBorder(new EmptyBorder(7, 14, 7, 14));
    }

    public float getHoverAmount() {
        return hover;
    }

    public float getPressAmount() {
        return press;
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

    private void startRipple(int x, int y) {
        rippleX = x;
        rippleY = y;
        ripple = 0f;
        if (rippleTimer != null) {
            rippleTimer.stop();
        }
        rippleTimer = Animator.run(520, t -> {
            ripple = t;
            repaint();
        }, () -> {
            ripple = 1f;
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(18, height - 2);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!isEnabled()) {
            g2.setColor(Theme.alpha(Color.WHITE, 5));
            g2.fillRoundRect(0, 0, width, height, radius, radius);
            g2.setColor(Theme.alpha(Theme.MUTED, 120));
            g2.setFont(getFont());
            FontMetrics metrics = g2.getFontMetrics();
            String text = getText() == null ? "" : getText();
            g2.drawString(text, (width - metrics.stringWidth(text)) / 2,
                    (height + metrics.getAscent() - metrics.getDescent()) / 2);
            g2.dispose();
            return;
        }

        // The label sinks slightly while the button is held down.
        float lift = press * 0.8f;
        if (style == Style.GHOST) {
            g2.setColor(Theme.alpha(Color.WHITE, 8 + Math.round(hover * 18)));
            g2.fillRoundRect(0, 0, width, height, radius, radius);
            g2.setColor(Theme.mix(Theme.BORDER, Theme.ACCENT, hover));
            g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);
        } else {
            Color base = style == Style.SUCCESS ? Theme.SUCCESS : Theme.ACCENT;
            Color pressed = Theme.mix(base, Color.BLACK, press * 0.30f);
            Color top = Theme.brighten(pressed, 0.16f + hover * 0.10f);
            Color bottom = Theme.brighten(pressed, hover * 0.05f);
            if (hover > 0.02f) {
                g2.setColor(Theme.alpha(base, Math.round(55 * hover)));
                g2.fillRoundRect(-2, -2 + Math.round(lift), width + 4, height + 4, radius + 2, radius + 2);
            }
            g2.setPaint(new GradientPaint(0, 0, top, 0, height, bottom));
            g2.fillRoundRect(0, 0, width, height, radius, radius);
            g2.setColor(Theme.alpha(Color.WHITE, 40 + Math.round(28 * hover)));
            g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);
        }

        // Ripple: a circle that grows from the click point and fades out.
        if (ripple < 0.999f) {
            Graphics2D clip = (Graphics2D) g2.create();
            clip.clip(new RoundRectangle2D.Float(0, 0, width, height, radius, radius));
            float spread = Easing.outCubic(ripple) * Math.max(width, height) * 1.3f;
            clip.setColor(new Color(255, 255, 255, Math.round(70 * (1f - ripple))));
            clip.fill(new Ellipse2D.Float(rippleX - spread, rippleY - spread, spread * 2, spread * 2));
            clip.dispose();
        }
        g2.dispose();

        Graphics2D g3 = (Graphics2D) g.create();
        g3.translate(0, lift);
        super.paintComponent(g3);
        g3.dispose();
    }
}
