package com.quiz.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.HashSet;
import java.util.Set;

/**
 * The colours, the font and the small factory methods for labels that the rest
 * of the interface uses.
 * <p>
 * Keeping the palette in one class is what makes the screens consistent: no
 * screen picks its own colour, they all ask here. The font family is chosen at
 * startup from a list of common families, so the program looks the same on
 * Windows, macOS and Linux without shipping a font file.
 */
public final class Theme {
    public static final Color BG_TOP = new Color(0x0D1022);
    public static final Color BG_BOTTOM = new Color(0x161B36);
    public static final Color CARD = new Color(0x1A1F3C);
    public static final Color CARD_ALT = new Color(0x232948);
    public static final Color FIELD = new Color(0x121732);
    public static final Color BORDER = new Color(0x2F3560);
    public static final Color ACCENT = new Color(0x7C5CFF);
    public static final Color ACCENT_SOFT = new Color(0x39D2C0);
    public static final Color SUCCESS = new Color(0x37D399);
    public static final Color DANGER = new Color(0xFF6B6B);
    public static final Color TEXT = new Color(0xF2F3FB);
    public static final Color MUTED = new Color(0x9AA0C4);

    private static final String[] FONT_CANDIDATES = {
            "Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto",
            "Noto Sans", "Liberation Sans", "DejaVu Sans", "Carlito"
    };

    // Resolved once at startup, after checking which fonts the system has.
    private static final String FONT_FAMILY = pickFontFamily();

    private Theme() {
    }

    private static String pickFontFamily() {
        Set<String> available = new HashSet<>();
        String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String name : names) {
            available.add(name);
        }
        for (String candidate : FONT_CANDIDATES) {
            if (available.contains(candidate)) {
                return candidate;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int size, int style) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, style));
        label.setForeground(color);
        return label;
    }

    // An HTML label is the simplest way to get wrapped text in Swing.
    public static JLabel htmlLabel(String text, int size, int style, Color color, int width) {
        JLabel label = new JLabel("<html><div style='width:" + width + "px'>" + escape(text) + "</div></html>");
        label.setFont(font(size, style));
        label.setForeground(color);
        return label;
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color mix(Color a, Color b, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * r),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * r),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * r));
    }

    public static Color brighten(Color color, float amount) {
        return mix(color, Color.WHITE, amount);
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        pane.getVerticalScrollBar().setOpaque(false);
        styleScrollBar(pane.getVerticalScrollBar());
        return pane;
    }

    public static JScrollPane scrollTracking(Component view) {
        return scroll(new com.quiz.ui.components.ScrollWrapper(view));
    }

    public static void styleScrollBar(JScrollBar bar) {
        bar.setUI(new ThinScrollBarUI());
        bar.setPreferredSize(new java.awt.Dimension(10, 10));
        bar.setOpaque(false);
    }

    public static Component gap(int width, int height) {
        return javax.swing.Box.createRigidArea(new java.awt.Dimension(width, height));
    }

    public static void transparent(JComponent component) {
        component.setOpaque(false);
    }
}
