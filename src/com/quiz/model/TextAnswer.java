package com.quiz.model;

public class TextAnswer implements Answer {
    private final String text;

    public TextAnswer(String text) {
        this.text = text == null ? "" : text.trim();
    }

    public String getText() {
        return text;
    }

    @Override
    public String displayText() {
        return text.isEmpty() ? "No answer" : text;
    }
}
