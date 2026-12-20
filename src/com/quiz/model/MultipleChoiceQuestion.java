package com.quiz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MultipleChoiceQuestion extends Question {
    private final List<String> options;
    private final int correctIndex;

    public MultipleChoiceQuestion(String id, String prompt, int points, List<String> options, int correctIndex) {
        super(id, prompt, points);
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("A multiple choice question needs at least 2 options.");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("The correct option index is out of range.");
        }
        this.options = Collections.unmodifiableList(new ArrayList<>(options));
        this.correctIndex = correctIndex;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public boolean isCorrect(Answer answer) {
        return answer instanceof ChoiceAnswer
                && ((ChoiceAnswer) answer).getOptionIndex() == correctIndex;
    }

    @Override
    public String getCorrectAnswerText() {
        return options.get(correctIndex);
    }

    @Override
    public String describeAnswer(Answer answer) {
        // Only a ChoiceAnswer can be right here; any other answer type is wrong.
        if (answer instanceof ChoiceAnswer) {
            int index = ((ChoiceAnswer) answer).getOptionIndex();
            if (index >= 0 && index < options.size()) {
                return options.get(index);
            }
        }
        return super.describeAnswer(answer);
    }
}
