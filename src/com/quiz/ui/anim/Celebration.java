package com.quiz.ui.anim;

import com.quiz.ui.theme.Theme;

import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The confetti shown on the result screen when an attempt is passed.
 * <p>
 * Each piece is a small particle with its own position, speed, spin and
 * colour. Gravity is added to the vertical speed on every frame and the
 * horizontal speed is slowed slightly, which is enough to make the pieces arc
 * out of the score ring and fall off the screen.
 */
public final class Celebration {

    private static final int PIECES = 150;
    private static final int LIFE_MS = 3200;

    private static final class Piece {
        float x;
        float y;
        float vx;
        float vy;
        float size;
        float angle;
        float spin;
        float alpha;
        Color color;
        boolean round;
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final Random random = new Random();
    private Timer timer;
    private float elapsed;
    private float centerX;
    private float centerY;

    public void start(int width, int height, float centerX, float centerY) {
        stop();
        this.centerX = centerX > 0 ? centerX : width * 0.24f;
        this.centerY = centerY > 0 ? centerY : height * 0.42f;
        pieces.clear();
        Color[] palette = {Theme.ACCENT, Theme.ACCENT_SOFT, Theme.SUCCESS, Theme.brighten(Theme.ACCENT, 0.35f),
                new Color(0xFFD166)};
        for (int i = 0; i < PIECES; i++) {
            Piece piece = new Piece();
            double angle = -Math.PI / 2 + (random.nextDouble() - 0.5) * Math.PI * 1.7;
            double speed = 260 + random.nextDouble() * 560;
            piece.x = this.centerX;
            piece.y = this.centerY;
            piece.vx = (float) (Math.cos(angle) * speed) * 1.25f;
            piece.vy = (float) (Math.sin(angle) * speed);
            piece.size = 6 + random.nextFloat() * 8;
            piece.angle = random.nextFloat() * 360f;
            piece.spin = (random.nextFloat() - 0.5f) * 720f;
            piece.alpha = 0.85f + random.nextFloat() * 0.15f;
            piece.color = palette[random.nextInt(palette.length)];
            piece.round = random.nextBoolean();
            pieces.add(piece);
        }
        elapsed = 0f;
        long start = System.nanoTime();
        timer = new Timer(16, null);
        timer.addActionListener(event -> {
            float seconds = (System.nanoTime() - start) / 1000000000f;
            float delta = seconds - elapsed;
            elapsed = seconds;
            step(delta);
        });
        timer.start();
    }

    private void step(float delta) {
        float step = Math.min(0.05f, Math.max(0.001f, delta));
        for (Piece piece : pieces) {
            // Gravity, in pixels per second squared.
            piece.vy += 760f * step;
            // Air drag, so the pieces slow down sideways as they fly.
            piece.vx *= 0.992f;
            piece.x += piece.vx * step;
            piece.y += piece.vy * step;
            piece.angle += piece.spin * step;
        }
        if (elapsed * 1000f > LIFE_MS && timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public boolean isRunning() {
        return timer != null;
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        pieces.clear();
    }

    public void paint(Graphics2D g, int width, int height) {
        if (pieces.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float fade = 1f;
        float life = elapsed * 1000f;
        if (life > LIFE_MS - 700f) {
            fade = Math.max(0f, (LIFE_MS - life) / 700f);
        }

        float ring = Math.min(1f, life / 750f);
        if (ring < 1f) {
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 3; i++) {
                float local = Easing.outCubic(Math.min(1f, Math.max(0f, ring - i * 0.18f) / (1f - i * 0.18f)));
                float radius = 30 + local * 165f;
                int alpha = Math.round(80 * (1f - local));
                if (alpha <= 0) {
                    continue;
                }
                g2.setColor(Theme.alpha(Theme.ACCENT_SOFT, alpha));
                g2.draw(new Ellipse2D.Float(centerX - radius, centerY - radius, radius * 2, radius * 2));
            }
        }

        for (Piece piece : pieces) {
            int alpha = Math.round(255 * piece.alpha * fade);
            if (alpha <= 3) {
                continue;
            }
            g2.setColor(new Color(piece.color.getRed(), piece.color.getGreen(), piece.color.getBlue(), alpha));
            Graphics2D copy = (Graphics2D) g2.create();
            copy.translate(piece.x, piece.y);
            copy.rotate(Math.toRadians(piece.angle));
            if (piece.round) {
                copy.fill(new Ellipse2D.Float(-piece.size / 2f, -piece.size / 2f, piece.size, piece.size));
            } else {
                copy.fill(new RoundRectangle2D.Float(-piece.size / 2f, -piece.size / 2f,
                        piece.size, piece.size * 0.62f, 2f, 2f));
            }
            copy.dispose();
        }
        g2.dispose();
    }
}
