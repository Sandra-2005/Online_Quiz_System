package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/**
 * The tick, dash or cross shown next to a reviewed question on the result
 * screen. The shape is drawn with a path so it stays sharp at any size, and it
 * scales in when the row appears.
 */
public class MarkBadge extends JPanel {

    public enum Kind {
        CORRECT, PARTIAL, WRONG
    }

    private final Kind kind;
    private float drawn;
    private Timer drawTimer;

    public MarkBadge(Kind kind) {
        this.kind = kind;
        setOpaque(false);
        setPreferredSize(new Dimension(30, 30));
        setMaximumSize(new Dimension(30, 30));
        setMinimumSize(new Dimension(30, 30));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        drawn = 0f;
        if (drawTimer != null) {
            drawTimer.stop();
        }
        drawTimer = Animator.run(360, t -> {
            drawn = Easing.outBack(t);
            repaint();
        }, () -> {
            drawn = 1f;
            repaint();
        });
    }

    @Override
    public void removeNotify() {
        if (drawTimer != null) {
            drawTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight());
        Color color = kind == Kind.CORRECT ? Theme.SUCCESS
                : kind == Kind.PARTIAL ? Theme.ACCENT_SOFT : Theme.DANGER;

        float scale = Math.max(0.05f, Math.min(1.1f, drawn));
        g2.translate(size / 2.0, size / 2.0);
        g2.scale(scale, scale);
        g2.translate(-size / 2.0, -size / 2.0);

        g2.setColor(Theme.alpha(color, 58));
        g2.fillOval(0, 0, size, size);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // The path is written for a 30 pixel box and scaled to the real size.
        double unit = size / 30.0;
        Path2D shape = new Path2D.Double();
        if (kind == Kind.CORRECT) {
            shape.moveTo(9 * unit, 15.5 * unit);
            shape.lineTo(13.5 * unit, 20 * unit);
            shape.lineTo(21.5 * unit, 10.5 * unit);
            g2.draw(shape);
        } else if (kind == Kind.WRONG) {
            shape.moveTo(11 * unit, 11 * unit);
            shape.lineTo(19 * unit, 19 * unit);
            shape.moveTo(19 * unit, 11 * unit);
            shape.lineTo(11 * unit, 19 * unit);
            g2.draw(shape);
        } else {
            shape.moveTo(10 * unit, 15 * unit);
            shape.lineTo(20 * unit, 15 * unit);
            g2.draw(shape);
        }
        g2.dispose();
    }
}
