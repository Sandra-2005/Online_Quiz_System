package com.quiz.ui.screens;

import com.quiz.model.QuestionResult;
import com.quiz.model.Quiz;
import com.quiz.model.QuizResult;
import com.quiz.patterns.singleton.QuizManager;
import com.quiz.ui.MainFrame;
import com.quiz.ui.Screen;
import com.quiz.ui.anim.Animator;
import com.quiz.ui.anim.Celebration;
import com.quiz.ui.components.AppButton;
import com.quiz.ui.components.MarkBadge;
import com.quiz.ui.components.ScoreRing;
import com.quiz.ui.components.ScrollColumn;
import com.quiz.ui.components.ShadowCard;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * The screen shown after an attempt: the score ring and pass mark on the left,
 * the review of every question on the right.
 * <p>
 * The review rows come from the breakdown stored in the
 * {@link com.quiz.model.QuizResult}, so the screen only formats data that was
 * already scored. When the attempt passed, the celebration is started from the
 * middle of the ring.
 */
public class ResultScreen extends Screen {

    private final QuizResult result;
    private final Quiz quiz;
    private final Celebration celebration = new Celebration();
    private final ScoreRing ring;
    private final List<ShadowCard> entranceRows = new ArrayList<>();

    public ResultScreen(MainFrame frame, QuizResult result, Quiz quiz) {
        super(frame);
        this.result = result;
        this.quiz = quiz;
        this.ring = new ScoreRing(result.getPercentage(), result.isPassed());

        add(headerBar(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
        add(footerBar(), BorderLayout.SOUTH);
    }

    @Override
    public void onShow() {
        super.onShow();
        for (int i = 0; i < entranceRows.size(); i++) {
            entranceRows.get(i).playEntrance(120 + i * 55, 20, 0);
        }
        // Confetti only for a pass.
        if (result.isPassed()) {
            Animator.delay(110, () -> {
                Point center = SwingUtilities.convertPoint(ring, ring.getWidth() / 2, ring.getHeight() / 2, this);
                celebration.start(getWidth(), getHeight(), center.x, center.y);
            });
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();
        celebration.paint(g2, getWidth(), getHeight());
        g2.dispose();
    }

    @Override
    public void removeNotify() {
        celebration.stop();
        super.removeNotify();
    }

    private JPanel headerBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 22, 0));

        JPanel words = column();
        words.add(Theme.label("Attempt finished", 11, Font.BOLD, Theme.ACCENT_SOFT));
        words.add(Box.createVerticalStrut(8));
        words.add(Theme.label(result.getQuizTitle(), 24, Font.BOLD, Theme.TEXT));
        words.add(Box.createVerticalStrut(6));
        words.add(Theme.label(result.getStudentName() + "  \u00b7  " + result.getFinishedLabel()
                + "  \u00b7  " + quiz.getScoringStrategy().getName() + " grading", 12, Font.PLAIN, Theme.MUTED));
        bar.add(words, BorderLayout.WEST);
        return bar;
    }

    private JPanel body() {
        JPanel body = new JPanel(new BorderLayout(22, 0));
        body.setOpaque(false);
        body.add(summaryCard(), BorderLayout.WEST);
        body.add(reviewCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel summaryCard() {
        ShadowCard card = new ShadowCard(Theme.CARD, 22);
        card.setBorder(new EmptyBorder(26, 22, 26, 22));
        card.setPreferredSize(new Dimension(330, 100));

        JPanel content = column();
        ring.setAlignmentX(CENTER_ALIGNMENT);
        content.add(ring);
        content.add(Box.createVerticalStrut(18));

        JLabel score = Theme.label(result.getScore() + " / " + result.getMaxScore() + " points",
                18, Font.BOLD, Theme.TEXT);
        score.setAlignmentX(CENTER_ALIGNMENT);
        content.add(score);
        content.add(Box.createVerticalStrut(8));

        JLabel pass = Theme.label(result.isPassed() ? "Passed" : "Below the pass mark", 12,
                Font.BOLD, result.isPassed() ? Theme.SUCCESS : Theme.DANGER);
        pass.setAlignmentX(CENTER_ALIGNMENT);
        content.add(pass);
        content.add(Box.createVerticalStrut(6));

        JLabel passMark = Theme.label("Pass mark: " + result.getPassMark() + " points", 11,
                Font.PLAIN, Theme.MUTED);
        passMark.setAlignmentX(CENTER_ALIGNMENT);
        content.add(passMark);
        content.add(Box.createVerticalStrut(18));

        content.add(dividerLine());
        content.add(Box.createVerticalStrut(14));

        int correct = 0;
        int partial = 0;
        for (QuestionResult item : result.getBreakdown()) {
            if (item.isFullyCorrect()) {
                correct++;
            } else if (item.isPartlyCorrect()) {
                partial++;
            }
        }
        JLabel correctLabel = Theme.label(correct + " of " + result.getBreakdown().size()
                + " fully correct", 12, Font.PLAIN, Theme.MUTED);
        correctLabel.setAlignmentX(CENTER_ALIGNMENT);
        content.add(correctLabel);
        if (partial > 0) {
            content.add(Box.createVerticalStrut(6));
            JLabel partialLabel = Theme.label(partial + " with partial credit", 12, Font.PLAIN, Theme.MUTED);
            partialLabel.setAlignmentX(CENTER_ALIGNMENT);
            content.add(partialLabel);
        }
        content.add(Box.createVerticalGlue());

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel dividerLine() {
        JPanel line = new JPanel();
        line.setOpaque(false);
        line.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setAlignmentX(CENTER_ALIGNMENT);
        return line;
    }

    private JPanel reviewCard() {
        ShadowCard card = new ShadowCard(Theme.CARD, 22);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.label("Review", 15, Font.BOLD, Theme.TEXT), BorderLayout.WEST);
        heading.setBorder(new EmptyBorder(0, 0, 14, 0));
        card.add(heading, BorderLayout.NORTH);

        JPanel list = new ScrollColumn();
        for (QuestionResult item : result.getBreakdown()) {
            list.add(reviewRow(item));
            list.add(Box.createVerticalStrut(12));
        }
        list.add(Box.createVerticalGlue());

        JScrollPane scroll = Theme.scroll(list);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 8));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel reviewRow(QuestionResult item) {
        ShadowCard row = new ShadowCard(Theme.CARD_ALT, 16);
        row.setBorder(new EmptyBorder(14, 16, 14, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        entranceRows.add(row);

        // Green for correct, teal for partial credit, red for wrong.
        Color color = item.isFullyCorrect() ? Theme.SUCCESS
                : item.isPartlyCorrect() ? Theme.ACCENT_SOFT : Theme.DANGER;
        MarkBadge.Kind kind = item.isFullyCorrect() ? MarkBadge.Kind.CORRECT
                : item.isPartlyCorrect() ? MarkBadge.Kind.PARTIAL : MarkBadge.Kind.WRONG;
        JPanel badgeHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeHolder.setOpaque(false);
        badgeHolder.setBorder(new EmptyBorder(4, 0, 0, 14));
        badgeHolder.add(new MarkBadge(kind));
        row.add(badgeHolder, BorderLayout.WEST);

        JPanel text = column();
        text.add(Theme.htmlLabel(item.getQuestion().getPrompt(), 13, Font.BOLD, Theme.TEXT, 560));
        text.add(Box.createVerticalStrut(8));
        text.add(Theme.htmlLabel("Your answer: " + item.getQuestion().describeAnswer(item.getAnswer()),
                12, Font.PLAIN, Theme.alpha(Theme.MUTED, 220), 560));
        text.add(Box.createVerticalStrut(4));
        text.add(Theme.htmlLabel("Correct answer: " + item.getQuestion().getCorrectAnswerText(),
                12, Font.PLAIN, Theme.SUCCESS, 560));
        row.add(text, BorderLayout.CENTER);

        JLabel points = Theme.label(item.getPointsEarned() + " / " + item.getQuestion().getPoints() + " pt",
                12, Font.BOLD, color);
        JPanel pointsHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pointsHolder.setOpaque(false);
        pointsHolder.add(points);
        row.add(pointsHolder, BorderLayout.EAST);
        return row;
    }

    private JPanel footerBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(20, 0, 0, 0));

        AppButton home = new AppButton("Back to home", AppButton.Style.GHOST);
        home.addActionListener(e -> frame.showHome());
        bar.add(home);

        AppButton again = new AppButton("Try again", AppButton.Style.PRIMARY);
        again.addActionListener(e -> frame.showQuiz(
                QuizManager.getInstance().startQuiz(quiz.getId(), result.getStudentName())));
        bar.add(again);
        return bar;
    }
}
