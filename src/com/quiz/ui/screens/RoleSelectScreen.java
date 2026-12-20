package com.quiz.ui.screens;

import com.quiz.model.Role;
import com.quiz.model.User;
import com.quiz.patterns.factory.UserFactory;
import com.quiz.ui.MainFrame;
import com.quiz.ui.Screen;
import com.quiz.ui.components.AppButton;
import com.quiz.ui.components.AppTextField;
import com.quiz.ui.components.AvatarPanel;
import com.quiz.ui.components.RoleCircle;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

/**
 * The first screen: three role circles and a name field.
 * <p>
 * The screen only collects two values and then asks the
 * {@link com.quiz.patterns.factory.UserFactory} for the matching user object;
 * it never creates an {@code Admin}, {@code Teacher} or {@code Student}
 * itself. The circles are given a staggered entrance so they appear one after
 * another.
 */
public class RoleSelectScreen extends Screen {

    private final Map<Role, RoleCircle> circles = new EnumMap<>(Role.class);
    private final AppTextField nameField = new AppTextField(20);
    private final JLabel hint = Theme.label(" ", 12, Font.PLAIN, Theme.DANGER);
    private Role selectedRole = Role.STUDENT;

    public RoleSelectScreen(MainFrame frame) {
        super(frame);
        add(brandBar(), BorderLayout.NORTH);
        add(centerPanel(), BorderLayout.CENTER);
        select(Role.STUDENT);
    }

    @Override
    public void onShow() {
        super.onShow();
        // Each circle starts 95 ms after the one before it.
        int index = 0;
        for (Role role : Role.values()) {
            circles.get(role).playEntrance(70 + index * 95);
            index++;
        }
    }

    private JPanel brandBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new AvatarPanel("Q"));

        JPanel words = column();
        words.add(Theme.label("Online Quiz System", 15, Font.BOLD, Theme.TEXT));
        brand.add(words);
        bar.add(brand, BorderLayout.WEST);
        return bar;
    }

    private JPanel centerPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.CENTER;

        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 26, 0);
        center.add(circlesRow(), gc);

        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 0, 0);
        center.add(nameBlock(), gc);

        gc.gridy = 3;
        gc.insets = new Insets(22, 0, 0, 0);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actions.setOpaque(false);
        AppButton cont = new AppButton("Continue", AppButton.Style.PRIMARY);
        cont.addActionListener(e -> continueToHome());
        actions.add(cont);
        center.add(actions, gc);

        gc.gridy = 4;
        gc.insets = new Insets(10, 0, 0, 0);
        center.add(hint, gc);

        return center;
    }

    private JPanel circlesRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 34, 0));
        row.setOpaque(false);
        for (Role role : Role.values()) {
            RoleCircle circle = new RoleCircle(role);
            circle.setOnClick(() -> select(role));
            circles.put(role, circle);
            row.add(circle);
        }
        row.setPreferredSize(new Dimension((140 + 84) * 3 + 68, 40 + 140 + 46));
        return row;
    }

    private JPanel nameBlock() {
        JPanel block = column();
        block.add(fieldLabel("Your name"));
        block.add(Box.createVerticalStrut(8));
        nameField.setPlaceholder("Type your name");
        nameField.addActionListener(e -> continueToHome());
        block.add(stretch(nameField));
        block.setPreferredSize(new Dimension(360, 70));
        return block;
    }

    private void select(Role role) {
        selectedRole = role;
        for (Map.Entry<Role, RoleCircle> entry : circles.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == role);
        }
        hint.setText(" ");
    }

    private void continueToHome() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            hint.setText("Type your name first.");
            return;
        }
        // The screen knows the role, the factory knows the class.
        User user = UserFactory.createUser(selectedRole, name);
        frame.setUser(user);
        frame.showHome();
    }
}
