package com.quiz.ui.components;

import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Easing;
import com.quiz.ui.theme.Theme;

import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * A text field with a rounded border, a placeholder and a soft glow while it
 * has the focus.
 * <p>
 * The placeholder is drawn by hand after the normal painting, because Swing
 * text fields have no built-in placeholder support.
 */
public class AppTextField extends JTextField {

    private String placeholder = "";
    private float focus;
    private Timer focusTimer;

    public AppTextField(int columns) {
        super(columns);
        setOpaque(false);
        setForeground(Theme.TEXT);
        setCaretColor(Theme.TEXT);
        setSelectionColor(Theme.alpha(Theme.ACCENT, 120));
        setSelectedTextColor(Theme.TEXT);
        setFont(Theme.font(15, java.awt.Font.PLAIN));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                animateFocus(1f);
            }

            @Override
            public void focusLost(FocusEvent e) {
                animateFocus(0f);
            }
        });
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        repaint();
    }

    private void animateFocus(float target) {
        float from = focus;
        if (focusTimer != null) {
            focusTimer.stop();
        }
        focusTimer = Animator.run(200, t -> {
            focus = Easing.lerp(from, target, Easing.outCubic(t));
            repaint();
        }, () -> focus = target);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (focus > 0.01f) {
            g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(46 * focus)));
            g2.fillRoundRect(-2, -2, getWidth() + 4, getHeight() + 4, 14, 14);
        }
        g2.setColor(Theme.FIELD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.setColor(Theme.mix(Theme.BORDER, Theme.ACCENT, focus));
        g2.setStroke(new BasicStroke(1f + focus));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();

        super.paintComponent(g);

        // Placeholder only while the field is empty.
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g3.setColor(Theme.alpha(Theme.MUTED, Math.round(170 - focus * 40)));
            g3.setFont(getFont());
            Insets insets = getInsets();
            FontMetrics metrics = g3.getFontMetrics();
            int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
            g3.drawString(placeholder, insets.left, y);
            g3.dispose();
        }
    }
}
