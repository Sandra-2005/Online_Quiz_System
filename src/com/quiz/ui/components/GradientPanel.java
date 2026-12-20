package com.quiz.ui.components;

import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;

/**
 * The background used by every screen: a diagonal gradient plus two soft
 * radial glows. Painting it in one component means the screens only have to
 * extend this class to get the same background.
 */
public class GradientPanel extends JPanel {
    public GradientPanel() {
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, width, height, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, width, height);

        paintGlow(g2, width * 0.15f, height * 0.02f, Math.max(width, height) * 0.55f, Theme.ACCENT, 62);
        paintGlow(g2, width * 0.92f, height * 0.95f, Math.max(width, height) * 0.5f, Theme.ACCENT_SOFT, 34);

        g2.dispose();
    }

    private void paintGlow(Graphics2D g2, float x, float y, float radius, Color color, int alpha) {
        if (radius <= 0) {
            return;
        }
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(x, y), radius,
                new float[]{0f, 1f},
                new Color[]{Theme.alpha(color, alpha), Theme.alpha(color, 0)}));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
