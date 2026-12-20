package com.quiz.ui.components;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * Wraps a single component so it can be scrolled. The builder form is one tall
 * card; putting it inside this wrapper lets the whole card move inside a
 * scroll pane instead of being squeezed.
 */
public class ScrollWrapper extends JPanel implements Scrollable {
    public ScrollWrapper(Component view) {
        super(new BorderLayout());
        setOpaque(false);
        add(view, BorderLayout.CENTER);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 18;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return Math.max(18, visibleRect.height - 24);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
