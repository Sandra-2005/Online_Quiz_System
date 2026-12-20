package com.quiz.model;

public class ChoiceAnswer implements Answer {
    private final int optionIndex;

    public ChoiceAnswer(int optionIndex) {
        this.optionIndex = optionIndex;
    }

    public int getOptionIndex() {
        return optionIndex;
    }

    @Override
    public String displayText() {
        return "Option " + (optionIndex + 1);
    }
}
