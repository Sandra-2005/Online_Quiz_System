package com.quiz.model;

public class BooleanAnswer implements Answer {
    private final boolean value;

    public BooleanAnswer(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    @Override
    public String displayText() {
        return value ? "True" : "False";
    }
}
