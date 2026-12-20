package com.quiz.model;

public class QuestionResult {
    private final Question question;
    private final Answer answer;
    private final int pointsEarned;

    public QuestionResult(Question question, Answer answer, int pointsEarned) {
        this.question = question;
        this.answer = answer;
        this.pointsEarned = pointsEarned;
    }

    public Question getQuestion() {
        return question;
    }

    public Answer getAnswer() {
        return answer;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public boolean isAnswered() {
        return answer != null;
    }

    public boolean isFullyCorrect() {
        return pointsEarned == question.getPoints();
    }

    public boolean isPartlyCorrect() {
        return pointsEarned > 0 && pointsEarned < question.getPoints();
    }
}
