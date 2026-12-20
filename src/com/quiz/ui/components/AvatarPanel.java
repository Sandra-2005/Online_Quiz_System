package com.quiz.ui.components;

import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * The round avatar with a single letter inside, used for the logo and for the
 * current user in the home header.
 */
public class AvatarPanel extends JPanel {
    private final String initial;

    public AvatarPanel(String initial) {
        this.initial = initial;
        setOpaque(false);
        setPreferredSize(new Dimension(46, 46));
        setMaximumSize(new Dimension(46, 46));
        setMinimumSize(new Dimension(46, 46));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight());
        g2.setPaint(new GradientPaint(0, 0, Theme.brighten(Theme.ACCENT, 0.18f), size, size, Theme.ACCENT_SOFT));
        g2.fillOval(0, 0, size, size);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(18, java.awt.Font.BOLD));
        FontMetrics metrics = g2.getFontMetrics();
        int x = (size - metrics.stringWidth(initial)) / 2;
        int y = (size + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(initial, x, y);
        g2.dispose();
    }
}
