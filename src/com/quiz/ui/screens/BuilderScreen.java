package com.quiz.ui.screens;

import com.quiz.model.Question;
import com.quiz.model.QuestionType;
import com.quiz.model.Quiz;
import com.quiz.patterns.builder.QuizDirector;
import com.quiz.patterns.builder.StandardQuizBuilder;
import com.quiz.patterns.factory.QuestionFactoryProvider;
import com.quiz.patterns.singleton.QuizManager;
import com.quiz.patterns.strategy.ScoringStrategy;
import com.quiz.patterns.strategy.StrategyCatalog;
import com.quiz.ui.MainFrame;
import com.quiz.ui.Screen;
import com.quiz.ui.components.AppButton;
import com.quiz.ui.components.AppComboBox;
import com.quiz.ui.components.AppTextField;
import com.quiz.ui.components.FormColumn;
import com.quiz.ui.components.RemoveButton;
import com.quiz.ui.components.ScrollColumn;
import com.quiz.ui.components.ShadowCard;
import com.quiz.ui.theme.Theme;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * The screen where a teacher or an administrator builds a quiz: the settings
 * on the left, the question editor in the middle and the list of questions
 * added so far on the right.
 * <p>
 * Two patterns meet here. Each question is created by the factory that matches
 * the selected type, and the quiz itself is put together by the
 * {@link com.quiz.patterns.builder.QuizDirector} with a
 * {@link com.quiz.patterns.builder.StandardQuizBuilder} when "Create quiz" is
 * pressed. The screen itself never calls a question constructor or a quiz
 * constructor.
 */
public class BuilderScreen extends Screen {
    private final List<Question> questions = new ArrayList<>();
    private final List<ShadowCard> entranceRows = new ArrayList<>();

    private final AppTextField titleField = new AppTextField(18);
    private final AppTextField descriptionField = new AppTextField(18);
    private final AppComboBox<Integer> timeBox = new AppComboBox<>(
            new Integer[]{1, 2, 5, 10, 15, 20, 30, 45, 60});
    private final AppComboBox<String> strategyBox;
    private final AppComboBox<QuestionType> typeBox = new AppComboBox<>(QuestionType.values());

    private final AppTextField promptField = new AppTextField(20);
    private final AppComboBox<Integer> pointsBox = new AppComboBox<>(new Integer[]{1, 2, 3, 4, 5});

    private final AppTextField[] optionFields = {
            new AppTextField(8), new AppTextField(8), new AppTextField(8), new AppTextField(8)
    };
    private final AppComboBox<String> correctBox = new AppComboBox<>(new String[]{"1", "2", "3", "4"});
    private final AppComboBox<String> trueFalseBox = new AppComboBox<>(new String[]{"True", "False"});
    private final AppTextField acceptedField = new AppTextField(20);
    private final AppTextField keywordsField = new AppTextField(20);

    private final JPanel typeSpecific = new JPanel(new CardLayout());
    private final JPanel questionList = new ScrollColumn();
    private final JLabel questionCount = Theme.label("", 12, Font.PLAIN, Theme.MUTED);
    private final JLabel hint = Theme.label(" ", 12, Font.PLAIN, Theme.DANGER);
    private final JLabel createHint = Theme.label(" ", 12, Font.PLAIN, Theme.DANGER);

    public BuilderScreen(MainFrame frame) {
        super(frame);

        List<String> names = new ArrayList<>();
        for (ScoringStrategy strategy : StrategyCatalog.all()) {
            names.add(strategy.getName());
        }
        strategyBox = new AppComboBox<>(names.toArray(new String[0]));
        timeBox.setSelectedItem(10);
        pointsBox.setSelectedItem(1);

        add(headerBar(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
        // Without this listener the fields would not follow the selected type.
        typeBox.addActionListener(e -> updateTypeCard());
        refreshQuestionList();
        updateTypeCard();
    }

    @Override
    public void onShow() {
        super.onShow();
        for (int i = 0; i < entranceRows.size(); i++) {
            entranceRows.get(i).playEntrance(110 + i * 55, 18, 0);
        }
    }

    private JPanel headerBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 22, 0));
        bar.add(titleBlock("Build a quiz", null), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        AppButton back = new AppButton("Back to home", AppButton.Style.GHOST);
        back.addActionListener(e -> frame.showHome());
        actions.add(back);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private JPanel body() {
        JPanel body = new JPanel(new BorderLayout(22, 0));
        body.setOpaque(false);

        JScrollPane formScroll = Theme.scrollTracking(formCard());
        formScroll.setBorder(new EmptyBorder(0, 0, 0, 12));
        body.add(formScroll, BorderLayout.CENTER);
        body.add(listCard(), BorderLayout.EAST);
        return body;
    }

    private JPanel formCard() {
        ShadowCard card = new ShadowCard(Theme.CARD, 22);
        card.setBorder(new EmptyBorder(22, 24, 24, 24));

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.weighty = 0;

        constraints.gridx = 0;
        constraints.weightx = 0.5;
        constraints.insets = new Insets(0, 0, 0, 0);
        columns.add(settingsColumn(), constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 26, 0, 0);
        columns.add(questionColumn(), constraints);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(columns, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);
        return card;
    }

    private JPanel settingsColumn() {
        FormColumn column = new FormColumn();
        column.add(sectionLabel("Quiz settings"));

        column.add(fieldLabel("Quiz title"), 16);
        titleField.setPlaceholder("e.g. Design Patterns Check");
        column.add(titleField, 8);

        column.add(fieldLabel("Description (optional)"), 14);
        descriptionField.setPlaceholder("One line about what this quiz covers");
        column.add(descriptionField, 8);

        column.add(fieldLabel("Time limit (minutes)"), 14);
        column.add(timeBox, 8);

        column.add(fieldLabel("Grading strategy"), 14);
        column.add(strategyBox, 8);
        return column;
    }

    private JPanel questionColumn() {
        FormColumn column = new FormColumn();
        column.add(sectionLabel("Add a question"));

        JPanel typeAndPoints = new JPanel(new GridBagLayout());
        typeAndPoints.setOpaque(false);
        GridBagConstraints pair = new GridBagConstraints();
        pair.gridy = 0;
        pair.fill = GridBagConstraints.HORIZONTAL;
        pair.anchor = GridBagConstraints.NORTHWEST;
        pair.gridx = 0;
        pair.weightx = 0.5;
        typeAndPoints.add(pair("Question type", typeBox), pair);
        pair.gridx = 1;
        pair.insets = new Insets(0, 14, 0, 0);
        typeAndPoints.add(pair("Points", pointsBox), pair);
        column.add(typeAndPoints, 16);

        column.add(fieldLabel("Question"), 14);
        promptField.setPlaceholder("Type the question as the student will see it");
        column.add(promptField, 8);

        buildTypeCards();
        column.add(typeSpecific, 14);

        column.add(hint, 6);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        addRow.setOpaque(false);
        AppButton add = new AppButton("Add question", AppButton.Style.PRIMARY);
        add.addActionListener(e -> addQuestion());
        addRow.add(add);
        column.add(addRow, 6);
        return column;
    }

    private JPanel pair(String labelText, javax.swing.JComponent input) {
        FormColumn column = new FormColumn();
        column.add(fieldLabel(labelText));
        column.add(input, 8);
        return column;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = Theme.label(text, 12, Font.BOLD, Theme.ACCENT_SOFT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void buildTypeCards() {
        typeSpecific.setOpaque(false);

        FormColumn multipleChoice = new FormColumn();
        multipleChoice.add(fieldLabel("Options (four)"));
        JPanel optionsGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        optionsGrid.setOpaque(false);
        for (int i = 0; i < optionFields.length; i++) {
            optionFields[i].setPlaceholder("Option " + (i + 1));
            optionsGrid.add(optionFields[i]);
        }
        multipleChoice.add(optionsGrid, 8);
        multipleChoice.add(fieldLabel("Correct option"), 10);
        multipleChoice.add(correctBox, 8);

        FormColumn trueFalse = new FormColumn();
        trueFalse.add(fieldLabel("Correct answer"));
        trueFalse.add(trueFalseBox, 8);

        FormColumn shortAnswer = new FormColumn();
        shortAnswer.add(fieldLabel("Accepted answer"));
        acceptedField.setPlaceholder("e.g. strategy");
        shortAnswer.add(acceptedField, 8);
        shortAnswer.add(fieldLabel("Keywords for partial credit (comma separated)"), 10);
        keywordsField.setPlaceholder("e.g. strategy, algorithm");
        shortAnswer.add(keywordsField, 8);

        typeSpecific.add(multipleChoice, QuestionType.MULTIPLE_CHOICE.name());
        typeSpecific.add(trueFalse, QuestionType.TRUE_FALSE.name());
        typeSpecific.add(shortAnswer, QuestionType.SHORT_ANSWER.name());
    }

    private void updateTypeCard() {
        QuestionType type = (QuestionType) typeBox.getSelectedItem();
        if (type != null) {
            ((CardLayout) typeSpecific.getLayout()).show(typeSpecific, type.name());
        }
    }

    private JPanel listCard() {
        ShadowCard card = new ShadowCard(Theme.CARD, 22);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));
        card.setPreferredSize(new Dimension(400, 100));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.label("Questions added", 15, Font.BOLD, Theme.TEXT), BorderLayout.WEST);
        heading.add(questionCount, BorderLayout.EAST);
        heading.setBorder(new EmptyBorder(0, 0, 14, 0));
        card.add(heading, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scroll(questionList);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 8));
        card.add(scroll, BorderLayout.CENTER);

        JPanel footer = column();
        footer.add(createHint);
        footer.add(Box.createVerticalStrut(8));
        AppButton create = new AppButton("Create quiz", AppButton.Style.SUCCESS);
        create.addActionListener(e -> createQuiz());
        footer.add(stretch(create));
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void addQuestion() {
        Question question = buildQuestionFromForm();
        if (question == null) {
            return;
        }
        questions.add(question);
        promptField.setText("");
        for (AppTextField field : optionFields) {
            field.setText("");
        }
        acceptedField.setText("");
        keywordsField.setText("");
        hint.setText(" ");
        refreshQuestionList();
    }

    private Question buildQuestionFromForm() {
        String prompt = promptField.getText().trim();
        if (prompt.isEmpty()) {
            hint.setText("Write the question first.");
            return null;
        }
        int points = (Integer) pointsBox.getSelectedItem();
        QuestionType type = (QuestionType) typeBox.getSelectedItem();

        try {
            // The combo box only chooses a factory; the factory builds the question.
            if (type == QuestionType.MULTIPLE_CHOICE) {
                List<String> options = new ArrayList<>();
                for (AppTextField field : optionFields) {
                    String option = field.getText().trim();
                    if (option.isEmpty()) {
                        hint.setText("Fill in all four options.");
                        return null;
                    }
                    options.add(option);
                }
                return QuestionFactoryProvider.multipleChoice()
                        .createQuestion(prompt, points, options, correctBox.getSelectedIndex());
            }
            if (type == QuestionType.TRUE_FALSE) {
                return QuestionFactoryProvider.trueFalse()
                        .createQuestion(prompt, points, trueFalseBox.getSelectedIndex() == 0);
            }
            List<String> accepted = splitList(acceptedField.getText());
            if (accepted.isEmpty()) {
                hint.setText("Add at least one accepted answer.");
                return null;
            }
            List<String> keywords = splitList(keywordsField.getText());
            return QuestionFactoryProvider.shortAnswer().createQuestion(prompt, points, accepted, keywords);
        } catch (RuntimeException ex) {
            hint.setText(ex.getMessage());
            return null;
        }
    }

    private List<String> splitList(String text) {
        List<String> items = new ArrayList<>();
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                items.add(trimmed);
            }
        }
        return items;
    }

    private void refreshQuestionList() {
        questionList.removeAll();
        questionCount.setText(questions.size() + " added");
        if (questions.isEmpty()) {
            questionList.add(Theme.htmlLabel("No questions yet.", 12, Font.PLAIN, Theme.MUTED, 320));
        }
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            ShadowCard row = new ShadowCard(Theme.CARD_ALT, 14);
            row.setBorder(new EmptyBorder(12, 14, 12, 12));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

            JPanel text = column();
            text.add(Theme.htmlLabel((i + 1) + ". " + question.getPrompt(), 12, Font.BOLD, Theme.TEXT, 290));
            text.add(Box.createVerticalStrut(4));
            text.add(Theme.label(question.getType().getLabel() + "  \u00b7  " + question.getPoints() + " pt",
                    11, Font.PLAIN, Theme.MUTED));
            row.add(text, BorderLayout.CENTER);

            RemoveButton remove = new RemoveButton();
            int index = i;
            remove.addActionListener(e -> {
                questions.remove(index);
                refreshQuestionList();
            });
            JPanel holder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            holder.setOpaque(false);
            holder.add(remove);
            row.add(holder, BorderLayout.EAST);

            entranceRows.add(row);
            row.playEntrance(0, 18, 0);
            questionList.add(row);
            questionList.add(Box.createVerticalStrut(10));
        }
        questionList.revalidate();
        questionList.repaint();
    }

    private void createQuiz() {
        try {
            // Director for the order of the steps, builder for the quiz itself.
            QuizDirector director = new QuizDirector(new StandardQuizBuilder());
            Quiz quiz = director.buildQuiz(
                    QuizManager.getInstance().newQuizId(),
                    titleField.getText().trim(),
                    descriptionField.getText().trim(),
                    questions,
                    // The name shown in the combo box becomes the strategy object of the quiz.
                    StrategyCatalog.byName((String) strategyBox.getSelectedItem()),
                    (Integer) timeBox.getSelectedItem());
            QuizManager.getInstance().addQuiz(quiz);
            frame.showHome();
        } catch (RuntimeException ex) {
            createHint.setText(ex.getMessage());
        }
    }
}
