package com.quiz.ui.components;

import com.quiz.ui.theme.Theme;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The small cross that removes a question from the list in the builder
 * screen. It turns red and gets a soft circle behind it when the mouse is over
 * it.
 */
public class RemoveButton extends JButton {
    private boolean hovered;

    public RemoveButton() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setPreferredSize(new Dimension(30, 30));
        setMaximumSize(new Dimension(30, 30));
        setMinimumSize(new Dimension(30, 30));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setToolTipText("Remove this question");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight());
        if (hovered) {
            g2.setColor(Theme.alpha(Theme.DANGER, 50));
            g2.fillOval(0, 0, size, size);
        }
        g2.setColor(hovered ? Theme.DANGER : Theme.MUTED);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int pad = size / 3;
        g2.drawLine(pad, pad, size - pad, size - pad);
        g2.drawLine(size - pad, pad, pad, size - pad);
        g2.dispose();
    }
}
