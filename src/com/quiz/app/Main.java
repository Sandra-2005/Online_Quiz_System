package com.quiz.app;

import com.quiz.ui.MainFrame;
import com.quiz.ui.theme.Theme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        // Smoother text on every platform; set before any window is created.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        installColours();

        // The whole GUI is built on the event dispatch thread, never on main.
        SwingUtilities.invokeLater(() -> {
            DemoData.seed();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static void installColours() {
        UIManager.put("Panel.background", Theme.BG_TOP);
        UIManager.put("OptionPane.background", Theme.CARD);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT);
        UIManager.put("Label.foreground", Theme.TEXT);
        UIManager.put("List.background", Theme.CARD_ALT);
        UIManager.put("List.foreground", Theme.TEXT);
        UIManager.put("List.selectionBackground", Theme.ACCENT);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.background", Theme.CARD_ALT);
        UIManager.put("ComboBox.foreground", Theme.TEXT);
        UIManager.put("ComboBox.selectionBackground", Theme.ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ScrollPane.background", Theme.BG_TOP);
        UIManager.put("ToolTip.background", Theme.CARD_ALT);
        UIManager.put("ToolTip.foreground", Theme.TEXT);
    }
}
