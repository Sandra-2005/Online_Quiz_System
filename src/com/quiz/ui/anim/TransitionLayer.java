package com.quiz.ui.anim;

import com.quiz.ui.theme.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * The glass pane that plays the change between two screens.
 * <p>
 * It holds a picture of the screen that is being left, slides it away while
 * fading it, and then hides itself. The new screen is already underneath, so
 * the user sees one screen slide off another.
 */
public class TransitionLayer extends JPanel {

    private static final int DURATION = 300;

    private BufferedImage snapshot;
    private Timer timer;
    private float progress = 1f;
    private int direction = 1;

    // Hidden until a transition plays, so it never blocks mouse clicks.
    public TransitionLayer() {
        setOpaque(false);
        setVisible(false);
    }

    public void play(BufferedImage snapshot, int direction) {
        if (snapshot == null) {
            return;
        }
        this.snapshot = snapshot;
        this.direction = direction;
        this.progress = 0f;
        if (timer != null) {
            timer.stop();
        }
        setVisible(true);
        timer = Animator.run(DURATION, t -> {
            progress = t;
            repaint();
        }, () -> {
            timer = null;
            this.snapshot = null;
            setVisible(false);
            repaint();
        });
    }

    public boolean isPlaying() {
        return timer != null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (snapshot == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        float eased = Easing.inOutCubic(progress);
        int shift = Math.round(direction * eased * Math.max(120f, getWidth() * 0.22f));

        g2.setColor(Theme.alpha(Theme.BG_TOP, Math.round(95 * (1f - eased))));
        g2.fillRect(0, 0, getWidth(), getHeight());

        float alpha = Math.max(0f, Math.min(1f, 1f - eased * 1.15f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, alpha)));
        g2.drawImage(snapshot, -shift, 0, null);
        g2.dispose();
    }
}
