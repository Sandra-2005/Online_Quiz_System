package com.quiz.ui;

import com.quiz.model.Quiz;
import com.quiz.model.QuizResult;
import com.quiz.model.QuizSession;
import com.quiz.model.User;
import com.quiz.ui.anim.TransitionLayer;
import com.quiz.ui.screens.BuilderScreen;
import com.quiz.ui.screens.HomeScreen;
import com.quiz.ui.screens.PlayScreen;
import com.quiz.ui.screens.ResultScreen;
import com.quiz.ui.screens.RoleSelectScreen;
import com.quiz.ui.theme.Theme;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * The application window. It owns the current user and switches between the
 * five screens.
 * <p>
 * Every screen is created fresh when it is shown and thrown away when the
 * user leaves it, so no screen keeps stale data. The snapshot taken before the
 * swap is handed to the {@link com.quiz.ui.anim.TransitionLayer} on the glass
 * pane, which is what produces the slide between screens.
 */
public class MainFrame extends JFrame {

    private static final int ROLE_SELECT = 0;
    private static final int HOME = 1;
    private static final int EDITOR = 2;
    private static final int RESULT = 3;

    private final JPanel root = new JPanel(new BorderLayout());
    private final TransitionLayer transition = new TransitionLayer();
    private User currentUser;
    private int depth = ROLE_SELECT;

    public MainFrame() {
        super("Online Quiz System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 830);
        setLocationRelativeTo(null);
        root.setBackground(Theme.BG_TOP);
        setContentPane(root);
        setGlassPane(transition);
        show(new RoleSelectScreen(this), ROLE_SELECT);
    }

    public User getUser() {
        return currentUser;
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    private void show(Screen screen, int newDepth) {
        // Picture of the old screen, drawn on top while the new one slides in.
        BufferedImage snapshot = snapshot();
        // Going deeper slides one way, going back the other way.
        int direction = newDepth >= depth ? 1 : -1;
        depth = newDepth;
        root.removeAll();
        root.add(screen, BorderLayout.CENTER);
        root.revalidate();
        root.repaint();
        screen.onShow();
        transition.play(snapshot, direction);
    }

    private BufferedImage snapshot() {
        int width = root.getWidth();
        int height = root.getHeight();
        if (width <= 0 || height <= 0 || root.getComponentCount() == 0) {
            return null;
        }
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        root.printAll(g2);
        g2.dispose();
        return image;
    }

    public void showRoleSelect() {
        show(new RoleSelectScreen(this), ROLE_SELECT);
    }

    public void showHome() {
        if (currentUser == null) {
            showRoleSelect();
            return;
        }
        show(new HomeScreen(this), HOME);
    }

    public void showBuilder() {
        show(new BuilderScreen(this), EDITOR);
    }

    public void showQuiz(QuizSession session) {
        show(new PlayScreen(this, session), EDITOR);
    }

    public void showResult(QuizResult result, Quiz quiz) {
        show(new ResultScreen(this, result, quiz), RESULT);
    }
}
