package com.quiz.ui;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.components.GradientPanel;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Common base for the five screens: the background, the entrance animation
 * and a few small layout helpers.
 * <p>
 * The entrance is done by painting the whole screen slightly transparent and
 * shifted down, then animating both to their normal values. Doing it in
 * {@code paintChildren} means each screen gets the effect without writing any
 * animation code of its own.
 */
public abstract class Screen extends GradientPanel {

    protected final MainFrame frame;

    private float entrance;
    private Timer entranceTimer;

    protected Screen(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(26, 34, 26, 34));
    }

    public void onShow() {
        if (entranceTimer != null) {
            entranceTimer.stop();
        }
        entrance = 0f;
        entranceTimer = Animator.run(330, t -> {
            entrance = Easing.outCubic(t);
            repaint();
        }, () -> {
            entrance = 1f;
            repaint();
        });
    }

    @Override
    // Fades and lifts the whole screen in one go while the entrance runs.
    protected void paintChildren(Graphics g) {
        if (entrance >= 1f) {
            super.paintChildren(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f + 0.65f * entrance));
        g2.translate(0, (1f - entrance) * 14f);
        super.paintChildren(g2);
        g2.dispose();
    }

    protected JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    protected JPanel titleBlock(String title, String subtitle) {
        JPanel panel = column();
        JLabel titleLabel = Theme.label(title, 26, Font.BOLD, Theme.TEXT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(titleLabel);
        if (subtitle != null && !subtitle.isEmpty()) {
            panel.add(Box.createVerticalStrut(5));
            JLabel subtitleLabel = Theme.label(subtitle, 13, Font.PLAIN, Theme.MUTED);
            subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(subtitleLabel);
        }
        return panel;
    }

    protected JLabel fieldLabel(String text) {
        JLabel label = Theme.label(text, 12, Font.BOLD, Theme.MUTED);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    // Makes a field fill the width of its column inside a BoxLayout.
    protected <T extends JComponent> T stretch(T component) {
        Dimension preferred = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        component.setAlignmentX(LEFT_ALIGNMENT);
        return component;
    }

    protected JPanel row(int gap) {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }
}
