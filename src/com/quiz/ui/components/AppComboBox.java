package com.quiz.ui.components;

import com.quiz.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A combo box that matches the rest of the interface: rounded field, dark
 * background and a small triangle instead of the default arrow button.
 * <p>
 * The popup list is styled through a cell renderer, because the default one
 * would paint a white list on top of the dark screen.
 */
public class AppComboBox<E> extends JComboBox<E> {
    public AppComboBox(E[] items) {
        super(items);
        setOpaque(false);
        setForeground(Theme.TEXT);
        setFont(Theme.font(14, java.awt.Font.PLAIN));
        setFocusable(false);
        setBorder(new EmptyBorder(8, 12, 8, 6));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JComponent component = (JComponent) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                component.setFont(Theme.font(14, java.awt.Font.PLAIN));
                component.setBorder(new EmptyBorder(6, 10, 6, 10));
                component.setOpaque(true);
                if (isSelected) {
                    component.setBackground(Theme.ACCENT);
                    component.setForeground(Color.WHITE);
                } else {
                    component.setBackground(Theme.CARD_ALT);
                    component.setForeground(Theme.TEXT);
                }
                return component;
            }
        });
        // The default arrow button is replaced with a drawn triangle.
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int width = getWidth();
                        int height = getHeight();
                        int centerX = width / 2;
                        int centerY = height / 2;
                        java.awt.geom.Path2D triangle = new java.awt.geom.Path2D.Double();
                        triangle.moveTo(centerX - 4.5, centerY - 2.5);
                        triangle.lineTo(centerX + 4.5, centerY - 2.5);
                        triangle.lineTo(centerX, centerY + 3.5);
                        triangle.closePath();
                        g2.setColor(Theme.MUTED);
                        g2.fill(triangle);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setPreferredSize(new java.awt.Dimension(22, 20));
                return arrow;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.FIELD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
