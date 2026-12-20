package com.quiz.ui.components;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * A vertical form built on {@code GridBagLayout}. Each call to
 * {@code add(component, gap)} puts the component in the next row with the
 * given space above it, which keeps the builder form readable instead of
 * repeating five lines of grid bag setup for every field.
 */
public class FormColumn extends JPanel {
    private final GridBagConstraints constraints = new GridBagConstraints();
    private int row;

    public FormColumn() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
    }

    public FormColumn add(JComponent component, int gapAbove) {
        constraints.gridy = row++;
        constraints.insets = new Insets(gapAbove, 0, 0, 0);
        add(component, constraints);
        return this;
    }

    public FormColumn add(JComponent component) {
        return add(component, 0);
    }
}
