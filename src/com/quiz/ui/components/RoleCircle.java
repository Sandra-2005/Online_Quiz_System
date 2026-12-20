package com.quiz.ui.components;

import com.quiz.model.Role;
import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/**
 * One of the three role circles on the first screen: a 140 pixel circle with
 * the role icon drawn inside it and the role name underneath.
 * <p>
 * All the states are drawn here rather than with images: the circle lifts and
 * glows on hover, the icon zooms slightly, a press sinks it, and the selected
 * circle gets a solid ring, a slow pulsing ring outside it, a tinted fill and
 * a teal name. The icons are drawn with lines, arcs and paths, so nothing has
 * to be loaded from disk.
 */
public class RoleCircle extends JPanel {

    private static final int DIAMETER = 140;
    private static final int TOP = 40;

    private final Role role;
    private boolean selected;
    private boolean hovered;
    private boolean pressed;
    private float hover;
    private float press;
    private float ring;
    private float entrance = 1f;
    private float pulse;
    private Timer hoverTimer;
    private Timer pressTimer;
    private Timer ringTimer;
    private Timer entranceTimer;
    private Timer pulseTimer;
    private Runnable onClick;

    public RoleCircle(Role role) {
        this.role = role;
        setOpaque(false);
        setLayout(null);
        setPreferredSize(new Dimension(DIAMETER + 84, TOP + DIAMETER + 46));
        setMinimumSize(new Dimension(DIAMETER + 84, TOP + DIAMETER + 46));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) {
                    onClick.run();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                animateHover(1f, 200);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                animateHover(0f, 240);
                animatePress(0f, 120);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                animatePress(1f, 90);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                animatePress(0f, 220);
            }
        });
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    public Role getRole() {
        return role;
    }

    public boolean isHovered() {
        return hovered;
    }

    public boolean isPressed() {
        return pressed;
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

    public void setSelected(boolean selected) {
        if (this.selected == selected) {
            return;
        }
        this.selected = selected;
        float from = ring;
        float to = selected ? 1f : 0f;
        if (ringTimer != null) {
            ringTimer.stop();
        }
        ringTimer = Animator.run(selected ? 340 : 170, t -> {
            ring = Easing.lerp(from, to, Easing.outCubic(t));
            repaint();
        }, () -> {
            ring = to;
            repaint();
        });
        updatePulse();
    }

    private void updatePulse() {
        if (selected) {
            if (pulseTimer == null) {
                pulseTimer = Animator.loop(40, () -> {
                    pulse += 0.09f;
                    if (pulse > (float) (Math.PI * 2)) {
                        pulse -= (float) (Math.PI * 2);
                    }
                    repaint();
                });
            }
        } else {
            if (pulseTimer != null) {
                pulseTimer.stop();
                pulseTimer = null;
            }
            pulse = 0f;
        }
    }

    public void playEntrance(int delayMs) {
        entrance = 0f;
        repaint();
        if (entranceTimer != null) {
            entranceTimer.stop();
        }
        Animator.delay(delayMs, () -> entranceTimer = Animator.run(430, t -> {
            entrance = Easing.outCubic(t);
            repaint();
        }, () -> {
            entrance = 1f;
            repaint();
        }));
    }

    @Override
    public void removeNotify() {
        if (pulseTimer != null) {
            pulseTimer.stop();
            pulseTimer = null;
        }
        if (hoverTimer != null) {
            hoverTimer.stop();
        }
        if (pressTimer != null) {
            pressTimer.stop();
        }
        if (ringTimer != null) {
            ringTimer.stop();
        }
        if (entranceTimer != null) {
            entranceTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (entrance < 1f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.02f, entrance)));
        }
        // Hover lifts the circle, a press pushes it back down.
        float lift = -hover * 8f + press * 5f;
        float scale = 1f + hover * 0.02f - press * 0.015f;
        float centerX = getWidth() / 2f;
        float centerY = TOP + DIAMETER / 2f;
        g2.translate(centerX, centerY + lift);
        g2.scale(scale, scale);
        g2.translate(-centerX, -centerY);
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int cx = getWidth() / 2;
        int cy = TOP + DIAMETER / 2;
        float radius = DIAMETER / 2f;
        float emphasis = Math.max(hover, ring);

        if (emphasis > 0.02f) {
            float glowRadius = radius * 1.45f;
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), glowRadius,
                    new float[]{0.5f, 1f},
                    new Color[]{Theme.alpha(Theme.ACCENT, Math.round(62 * emphasis)),
                            Theme.alpha(Theme.ACCENT, 0)}));
            g2.fill(new Ellipse2D.Float(cx - glowRadius, cy - glowRadius, glowRadius * 2f, glowRadius * 2f));
        }

        g2.setColor(new Color(0, 0, 0, 60));
        g2.fill(new Ellipse2D.Float(cx - radius + 3, cy - radius + 9, radius * 2f, radius * 2f));

        Color topColor = Theme.brighten(Theme.mix(Theme.CARD_ALT, Theme.ACCENT, ring * 0.34f), hover * 0.05f);
        g2.setPaint(new GradientPaint(cx, cy - radius, topColor, cx, cy + radius, Theme.CARD));
        g2.fill(new Ellipse2D.Float(cx - radius, cy - radius, radius * 2f, radius * 2f));

        Color border = Theme.mix(Theme.BORDER, Theme.ACCENT, Math.max(hover * 0.85f, ring));
        g2.setColor(border);
        g2.setStroke(new BasicStroke(1.2f + hover * 0.8f + ring * 1.5f));
        g2.draw(new Ellipse2D.Float(cx - radius + 1, cy - radius + 1, radius * 2f - 2, radius * 2f - 2));

        // The pulsing ring only exists on the selected circle.
        if (pulseTimer != null && ring > 0.02f) {
            float wave = (float) ((Math.sin(pulse) + 1) / 2);
            int alpha = Math.round((26 + 52 * wave) * ring);
            float pad = 8f + 3f * wave;
            g2.setColor(Theme.alpha(Theme.ACCENT, alpha));
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new Ellipse2D.Float(cx - radius - pad, cy - radius - pad,
                    (radius + pad) * 2f, (radius + pad) * 2f));
        }

        AffineTransform base = g2.getTransform();
        // The icon grows a little under the mouse and shrinks on press.
        float zoom = 1f + hover * 0.14f - press * 0.05f;
        g2.translate(cx, cy);
        g2.scale(zoom, zoom);
        g2.setColor(Theme.alpha(Theme.ACCENT_SOFT, 235));
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawIcon(g2, DIAMETER * 0.44);
        g2.setTransform(base);

        g2.setFont(Theme.font(15, Font.BOLD));
        g2.setColor(ring > 0.5f ? Theme.ACCENT_SOFT : Theme.TEXT);
        FontMetrics metrics = g2.getFontMetrics();
        String text = role.getLabel();
        int textX = (getWidth() - metrics.stringWidth(text)) / 2;
        int textY = TOP + DIAMETER + metrics.getAscent() + 12;
        g2.drawString(text, textX, textY);
        g2.dispose();
    }

    private void drawIcon(Graphics2D g2, double size) {
        if (role == Role.ADMIN) {
            double outer = size * 0.34;
            double inner = size * 0.15;
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI / 4 * i;
                g2.draw(new Line2D.Double(Math.cos(angle) * inner, Math.sin(angle) * inner,
                        Math.cos(angle) * outer, Math.sin(angle) * outer));
            }
            g2.draw(new Ellipse2D.Double(-inner, -inner, inner * 2, inner * 2));
            g2.draw(new Ellipse2D.Double(-outer * 0.78, -outer * 0.78, outer * 1.56, outer * 1.56));
        } else if (role == Role.TEACHER) {
            double halfWidth = size * 0.24;
            double halfHeight = size * 0.18;
            g2.draw(new RoundRectangle2D.Double(-halfWidth * 2, -halfHeight, halfWidth * 2, halfHeight * 2, 6, 6));
            g2.draw(new RoundRectangle2D.Double(0, -halfHeight, halfWidth * 2, halfHeight * 2, 6, 6));
            g2.draw(new Line2D.Double(0, -halfHeight + 4, 0, halfHeight - 4));
        } else {
            double halfWidth = size * 0.25;
            Path2D cap = new Path2D.Double();
            cap.moveTo(-halfWidth, -size * 0.05);
            cap.lineTo(0, -size * 0.22);
            cap.lineTo(halfWidth, -size * 0.05);
            cap.lineTo(0, size * 0.11);
            cap.closePath();
            g2.draw(cap);
            g2.draw(new Arc2D.Double(-size * 0.17, -size * 0.02, size * 0.34, size * 0.28, 180, 180, Arc2D.OPEN));
        }
    }
}
