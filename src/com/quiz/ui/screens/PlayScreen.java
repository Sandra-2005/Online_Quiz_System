package com.quiz.ui.screens;

import com.quiz.model.Answer;
import com.quiz.model.BooleanAnswer;
import com.quiz.model.ChoiceAnswer;
import com.quiz.model.MultipleChoiceQuestion;
import com.quiz.model.Question;
import com.quiz.model.QuizResult;
import com.quiz.model.QuizSession;
import com.quiz.model.ShortAnswerQuestion;
import com.quiz.model.TextAnswer;
import com.quiz.model.TrueFalseQuestion;
import com.quiz.patterns.observer.QuizEvent;
import com.quiz.patterns.observer.QuizObserver;
import com.quiz.ui.anim.Animator;
import com.quiz.ui.MainFrame;
import com.quiz.ui.Screen;
import com.quiz.ui.components.AnsweredBadge;
import com.quiz.ui.components.AppButton;
import com.quiz.ui.components.AppTextField;
import com.quiz.ui.components.OptionRow;
import com.quiz.ui.components.SegmentedProgress;
import com.quiz.ui.components.ShadowCard;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * The screen where a quiz is taken: one question at a time, a timer, the
 * progress bar and the navigation buttons.
 * <p>
 * This class is an observer of the {@link com.quiz.model.QuizSession}. It
 * registers itself in the constructor and redraws the question whenever the
 * session says the question changed, so the "Next" and "Back" buttons only
 * have to call {@code session.next()} and let the event come back. The two
 * small components it contains, the progress bar and the answered badge, are
 * observers as well.
 */
public class PlayScreen extends Screen implements QuizObserver {
    private final QuizSession session;
    private final ShadowCard questionCard = new ShadowCard(Theme.CARD, 24);
    private final SegmentedProgress progress;
    private final AnsweredBadge badge;
    private final JLabel timerLabel;
    private final JLabel positionLabel;
    private final AppButton backButton;
    private final AppButton nextButton;
    private final AppButton finishButton;
    private final ShadowCard timerPill;
    private final Timer clock;
    private int remainingSeconds;
    private boolean closing;

    public PlayScreen(MainFrame frame, QuizSession session) {
        super(frame);
        this.session = session;
        this.progress = new SegmentedProgress(session);
        this.badge = new AnsweredBadge(session);
        // The screen subscribes to the session; the session will call onQuizEvent.
        session.addObserver(this);

        remainingSeconds = session.getQuiz().getTimeLimitMinutes() * 60;
        timerLabel = Theme.label(formatTime(remainingSeconds), 14, Font.BOLD, Theme.TEXT);
        positionLabel = Theme.label("", 12, Font.PLAIN, Theme.MUTED);

        timerPill = new ShadowCard(Theme.CARD_ALT, 18);
        backButton = new AppButton("Back", AppButton.Style.GHOST);
        backButton.addActionListener(e -> session.previous());
        nextButton = new AppButton("Next", AppButton.Style.PRIMARY);
        nextButton.addActionListener(e -> session.next());
        finishButton = new AppButton("Finish", AppButton.Style.SUCCESS);
        finishButton.addActionListener(e -> finishQuiz());

        add(topBar(), BorderLayout.NORTH);
        add(questionArea(), BorderLayout.CENTER);
        add(bottomBar(), BorderLayout.SOUTH);

        renderQuestion();
        updateNavigation();

        clock = new Timer(1000, e -> tick());
        clock.start();
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel left = column();
        left.add(Theme.label(session.getQuiz().getTitle(), 18, Font.BOLD, Theme.TEXT));
        left.add(Box.createVerticalStrut(8));
        left.add(progress);
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        timerPill.setBorder(new EmptyBorder(8, 16, 8, 16));
        timerPill.add(timerLabel, BorderLayout.CENTER);
        right.add(timerPill);
        right.add(badge);

        AppButton exit = new AppButton("Exit", AppButton.Style.GHOST);
        exit.addActionListener(e -> exitQuiz());
        right.add(exit);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel questionArea() {
        JPanel area = new JPanel(new java.awt.GridBagLayout());
        area.setOpaque(false);
        questionCard.setBorder(new EmptyBorder(30, 34, 30, 34));

        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.anchor = java.awt.GridBagConstraints.CENTER;
        area.add(questionCard, constraints);
        return area;
    }

    private JPanel bottomBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(20, 0, 0, 0));

        bar.add(backButton, BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);
        center.add(positionLabel);
        bar.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(nextButton);
        right.add(finishButton);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void renderQuestion() {
        Question question = session.getCurrentQuestion();
        questionCard.removeAll();

        JPanel content = column();
        content.add(Theme.label("Question " + (session.getCurrentIndex() + 1) + " of "
                + session.getQuestionCount() + "  \u00b7  " + question.getType().getLabel()
                + "  \u00b7  " + question.getPoints() + " pt", 11, Font.BOLD, Theme.ACCENT_SOFT));
        content.add(Box.createVerticalStrut(12));
        content.add(Theme.htmlLabel(question.getPrompt(), 20, Font.BOLD, Theme.TEXT, 720));
        content.add(Box.createVerticalStrut(24));
        content.add(answerArea(question));

        questionCard.add(content, BorderLayout.NORTH);
        questionCard.revalidate();
        questionCard.repaint();
        questionCard.playEntrance(0, 22, 0);
    }

    private JComponent answerArea(Question question) {
        if (question instanceof MultipleChoiceQuestion) {
            MultipleChoiceQuestion choice = (MultipleChoiceQuestion) question;
            JPanel options = column();
            ButtonGroup group = new ButtonGroup();
            Answer current = session.getCurrentAnswer();
            for (int i = 0; i < choice.getOptions().size(); i++) {
                OptionRow row = new OptionRow(String.valueOf((char) ('A' + i)), choice.getOptions().get(i));
                if (current instanceof ChoiceAnswer && ((ChoiceAnswer) current).getOptionIndex() == i) {
                    row.setSelected(true);
                }
                int index = i;
                row.addActionListener(e -> session.answer(new ChoiceAnswer(index)));
                group.add(row);
                options.add(row);
                options.add(Box.createVerticalStrut(10));
            }
            return options;
        }

        if (question instanceof TrueFalseQuestion) {
            JPanel options = column();
            ButtonGroup group = new ButtonGroup();
            Answer current = session.getCurrentAnswer();
            OptionRow trueRow = new OptionRow("T", "True");
            OptionRow falseRow = new OptionRow("F", "False");
            if (current instanceof BooleanAnswer) {
                boolean value = ((BooleanAnswer) current).getValue();
                trueRow.setSelected(value);
                falseRow.setSelected(!value);
            }
            trueRow.addActionListener(e -> session.answer(new BooleanAnswer(true)));
            falseRow.addActionListener(e -> session.answer(new BooleanAnswer(false)));
            group.add(trueRow);
            group.add(falseRow);
            options.add(trueRow);
            options.add(Box.createVerticalStrut(10));
            options.add(falseRow);
            return options;
        }

        JPanel panel = column();
        AppTextField field = new AppTextField(30);
        field.setPlaceholder("Type your answer here");
        Answer current = session.getCurrentAnswer();
        if (current instanceof TextAnswer) {
            field.setText(((TextAnswer) current).getText());
        }
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                session.answer(new TextAnswer(field.getText()));
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                session.answer(new TextAnswer(field.getText()));
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                session.answer(new TextAnswer(field.getText()));
            }
        });
        panel.add(stretch(field));
        if (question instanceof ShortAnswerQuestion) {
            ShortAnswerQuestion shortAnswer = (ShortAnswerQuestion) question;
            if (!shortAnswer.getKeywords().isEmpty()) {
                panel.add(Box.createVerticalStrut(6));
                panel.add(Theme.label("Keywords: " + String.join(", ", shortAnswer.getKeywords()),
                        11, Font.PLAIN, Theme.MUTED));
            }
        }
        return panel;
    }

    private void updateNavigation() {
        backButton.setEnabled(!session.isFirstQuestion());
        nextButton.setVisible(!session.isLastQuestion());
        finishButton.setText(session.isLastQuestion() ? "Finish quiz" : "Finish early");
        positionLabel.setText("Question " + (session.getCurrentIndex() + 1) + " of " + session.getQuestionCount());
        backButton.getParent().revalidate();
    }

    private void tick() {
        if (closing) {
            return;
        }
        // One tick per second; at zero the attempt is finished automatically.
        remainingSeconds--;
        if (remainingSeconds <= 0) {
            remainingSeconds = 0;
            timerLabel.setText("00:00");
            finishQuiz();
            return;
        }
        timerLabel.setText(formatTime(remainingSeconds));
        boolean low = remainingSeconds <= 30;
        timerLabel.setForeground(low ? Theme.DANGER : Theme.TEXT);
        timerPill.setBorderColor(low ? Theme.alpha(Theme.DANGER, 200) : Theme.BORDER);
        if (low) {
            Animator.run(620, t -> timerPill.setFillColor(
                    Theme.mix(Theme.CARD_ALT, Theme.DANGER, 0.22f * (float) Math.sin(Math.PI * t))), null);
        }
    }

    private String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private void finishQuiz() {
        if (closing) {
            return;
        }
        closing = true;
        clock.stop();
        session.removeObserver(this);
        QuizResult result = session.finish();
        frame.showResult(result, session.getQuiz());
    }

    private void exitQuiz() {
        if (closing) {
            return;
        }
        closing = true;
        clock.stop();
        session.removeObserver(this);
        session.abandon();
        frame.showHome();
    }

    @Override
    // Redraw only when the question changed; ANSWERED is handled by the badges.
    public void onQuizEvent(QuizSession session, QuizEvent event) {
        if (event == QuizEvent.QUESTION_CHANGED) {
            renderQuestion();
            updateNavigation();
        }
    }
}
