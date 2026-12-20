package com.quiz.ui.screens;

import com.quiz.model.Quiz;
import com.quiz.model.QuizResult;
import com.quiz.model.QuizSession;
import com.quiz.model.User;
import com.quiz.patterns.singleton.QuizManager;
import com.quiz.patterns.singleton.ScoreManager;
import com.quiz.ui.MainFrame;
import com.quiz.ui.Screen;
import com.quiz.ui.components.AppButton;
import com.quiz.ui.components.AvatarPanel;
import com.quiz.ui.components.ScrollColumn;
import com.quiz.ui.components.ShadowCard;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * The screen after the role is chosen: the list of quizzes on the left and the
 * current user's results on the right.
 * <p>
 * Both halves read from the two singletons, {@code QuizManager} for the
 * quizzes and {@code ScoreManager} for the results, so this screen holds no
 * data of its own. The "New quiz" button only appears for a user whose role
 * allows building quizzes.
 */
public class HomeScreen extends Screen {

    private final User user;
    private final List<ShadowCard> entranceCards = new ArrayList<>();

    public HomeScreen(MainFrame frame) {
        super(frame);
        this.user = frame.getUser();
        add(headerBar(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
    }

    @Override
    public void onShow() {
        super.onShow();
        for (int i = 0; i < entranceCards.size(); i++) {
            entranceCards.get(i).playEntrance(70 + i * 65, 0, 18);
        }
    }

    private JPanel headerBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 24, 0));

        JPanel who = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        who.setOpaque(false);
        who.add(new AvatarPanel(user.getInitial()));

        JPanel words = column();
        words.add(Theme.label(user.getName(), 20, Font.BOLD, Theme.TEXT));
        who.add(words);
        bar.add(who, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(rolePill());
        // Students do not get the builder button; the role decides, not the screen.
        if (user.canBuildQuizzes()) {
            AppButton build = new AppButton("New quiz", AppButton.Style.PRIMARY);
            build.addActionListener(e -> frame.showBuilder());
            actions.add(build);
        }
        AppButton switchUser = new AppButton("Switch user", AppButton.Style.GHOST);
        switchUser.addActionListener(e -> {
            frame.setUser(null);
            frame.showRoleSelect();
        });
        actions.add(switchUser);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private JPanel rolePill() {
        ShadowCard pill = new ShadowCard(Theme.CARD_ALT, 18);
        pill.setBorder(new EmptyBorder(9, 16, 9, 16));
        pill.add(Theme.label(user.getRole().getLabel(), 12, Font.BOLD, Theme.ACCENT_SOFT), BorderLayout.CENTER);
        return pill;
    }

    private JPanel body() {
        JPanel body = new JPanel(new BorderLayout(22, 0));
        body.setOpaque(false);
        body.add(quizSection(), BorderLayout.CENTER);
        body.add(sideSection(), BorderLayout.EAST);
        return body;
    }

    private JPanel quizSection() {
        JPanel section = new JPanel(new BorderLayout(0, 14));
        section.setOpaque(false);

        List<Quiz> quizzes = QuizManager.getInstance().getQuizzes();
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.label("Quizzes", 18, Font.BOLD, Theme.TEXT), BorderLayout.WEST);
        heading.add(Theme.label(quizzes.size() + " available", 12, Font.PLAIN, Theme.MUTED), BorderLayout.EAST);
        section.add(heading, BorderLayout.NORTH);

        JPanel list = new ScrollColumn();
        if (quizzes.isEmpty()) {
            list.add(emptyState());
        } else {
            for (Quiz quiz : quizzes) {
                list.add(quizRow(quiz));
                list.add(Box.createVerticalStrut(14));
            }
        }
        list.add(Box.createVerticalGlue());

        JScrollPane scroll = Theme.scroll(list);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 10));
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    private JPanel emptyState() {
        ShadowCard card = new ShadowCard(Theme.CARD, 20);
        card.setBorder(new EmptyBorder(26, 26, 26, 26));
        card.add(Theme.htmlLabel("No quizzes yet.", 13,
                Font.PLAIN, Theme.MUTED, 520), BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        return card;
    }

    private JPanel quizRow(Quiz quiz) {
        ShadowCard card = new ShadowCard(Theme.CARD, 20);
        card.setBorder(new EmptyBorder(18, 22, 18, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        card.setInteractive(true);
        entranceCards.add(card);

        JPanel info = column();
        info.add(Theme.label(quiz.getTitle(), 16, Font.BOLD, Theme.TEXT));
        info.add(Box.createVerticalStrut(7));
        info.add(Theme.htmlLabel(quiz.getQuestionCount() + " questions  \u00b7  " + quiz.getTotalPoints()
                + " points  \u00b7  " + quiz.getTimeLimitMinutes() + " min  \u00b7  "
                + quiz.getScoringStrategy().getName() + " grading", 12, Font.PLAIN, Theme.MUTED, 620));
        if (!quiz.getDescription().isEmpty()) {
            info.add(Box.createVerticalStrut(5));
            info.add(Theme.htmlLabel(quiz.getDescription(), 12, Font.PLAIN,
                    Theme.alpha(Theme.MUTED, 190), 620));
        }
        card.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        AppButton start = new AppButton("Start", AppButton.Style.PRIMARY);
        start.addActionListener(e -> startQuiz(quiz));
        actions.add(start);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel sideSection() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new javax.swing.BoxLayout(side, javax.swing.BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(340, 100));

        side.add(resultsCard());
        side.add(Box.createVerticalGlue());
        return side;
    }

    private JPanel resultsCard() {
        ShadowCard card = new ShadowCard(Theme.CARD, 20);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        entranceCards.add(card);

        ScoreManager scores = ScoreManager.getInstance();
        JPanel content = column();
        content.add(Theme.label("Your results", 15, Font.BOLD, Theme.TEXT));
        content.add(Box.createVerticalStrut(14));

        // Only this user's attempts, matched by name.
        List<QuizResult> mine = scores.getResultsFor(user.getName());
        double average = 0;
        int best = 0;
        for (QuizResult result : mine) {
            average += result.getPercentage();
            best = Math.max(best, result.getPercentage());
        }
        if (!mine.isEmpty()) {
            average = average / mine.size();
        }

        content.add(statRow("Attempts", String.valueOf(mine.size())));
        content.add(Box.createVerticalStrut(9));
        content.add(statRow("Average", mine.isEmpty() ? "\u2014" : Math.round(average) + "%"));
        content.add(Box.createVerticalStrut(9));
        content.add(statRow("Best", mine.isEmpty() ? "\u2014" : best + "%"));

        if (!mine.isEmpty()) {
            content.add(Box.createVerticalStrut(16));
            content.add(Theme.label("Latest", 11, Font.BOLD, Theme.MUTED));
            content.add(Box.createVerticalStrut(8));
            List<QuizResult> recent = scores.getRecentResults(3);
            for (QuizResult result : recent) {
                content.add(Theme.htmlLabel(result.getQuizTitle() + " \u2014 " + result.getScore() + "/"
                        + result.getMaxScore() + " (" + result.getPercentage() + "%)", 12, Font.PLAIN,
                        Theme.alpha(Theme.MUTED, 210), 290));
                content.add(Box.createVerticalStrut(5));
            }
        }
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel statRow(String name, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(Theme.label(name, 13, Font.PLAIN, Theme.MUTED), BorderLayout.WEST);
        row.add(Theme.label(value, 13, Font.BOLD, Theme.TEXT), BorderLayout.EAST);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return row;
    }

    private void startQuiz(Quiz quiz) {
        QuizSession session = QuizManager.getInstance().startQuiz(quiz.getId(), user.getName());
        frame.showQuiz(session);
    }
}
