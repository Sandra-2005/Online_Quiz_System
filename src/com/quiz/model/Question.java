package com.quiz.model;

public abstract class Question {
    private final String id;
    private final String prompt;
    private final int points;

    protected Question(String id, String prompt, int points) {
        // A question worth nothing would make the total score meaningless.
        if (points <= 0) {
            throw new IllegalArgumentException("A question needs at least 1 point.");
        }
        this.id = id;
        this.prompt = prompt;
        this.points = points;
    }

    public String getId() {
        return id;
    }

    public String getPrompt() {
        return prompt;
    }

    public int getPoints() {
        return points;
    }

    public abstract QuestionType getType();

    public abstract boolean isCorrect(Answer answer);

    public abstract String getCorrectAnswerText();

    public String describeAnswer(Answer answer) {
        return answer == null ? "No answer" : answer.displayText();
    }

    @Override
    public String toString() {
        return "[" + getType().getLabel() + "] " + prompt;
    }
}
