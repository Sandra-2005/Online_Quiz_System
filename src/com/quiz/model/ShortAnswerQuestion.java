package com.quiz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShortAnswerQuestion extends Question {
    private final List<String> acceptedAnswers;
    private final List<String> keywords;

    public ShortAnswerQuestion(String id, String prompt, int points,
                               List<String> acceptedAnswers, List<String> keywords) {
        super(id, prompt, points);
        if (acceptedAnswers == null || acceptedAnswers.isEmpty()) {
            throw new IllegalArgumentException("A short answer question needs at least one accepted answer.");
        }
        this.acceptedAnswers = Collections.unmodifiableList(new ArrayList<>(acceptedAnswers));
        this.keywords = Collections.unmodifiableList(keywords == null ? new ArrayList<>() : new ArrayList<>(keywords));
    }

    public List<String> getAcceptedAnswers() {
        return acceptedAnswers;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.SHORT_ANSWER;
    }

    @Override
    public boolean isCorrect(Answer answer) {
        if (!(answer instanceof TextAnswer)) {
            return false;
        }
        String given = normalize(((TextAnswer) answer).getText());
        for (String accepted : acceptedAnswers) {
            if (normalize(accepted).equals(given)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getCorrectAnswerText() {
        return acceptedAnswers.get(0);
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        // Lower case, punctuation to spaces, and repeated spaces collapsed.
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim();
        return cleaned.replaceAll("\\s+", " ");
    }
}
