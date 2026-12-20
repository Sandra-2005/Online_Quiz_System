package com.quiz.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class QuizResult {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    private final String quizTitle;
    private final String studentName;
    private final int score;
    private final int maxScore;
    private final int passMark;
    private final List<QuestionResult> breakdown;
    private final LocalDateTime finishedAt;

    public QuizResult(String quizTitle, String studentName, int score, int maxScore, int passMark,
                      List<QuestionResult> breakdown, LocalDateTime finishedAt) {
        this.quizTitle = quizTitle;
        this.studentName = studentName;
        this.score = score;
        this.maxScore = maxScore;
        this.passMark = passMark;
        this.breakdown = Collections.unmodifiableList(new ArrayList<>(breakdown));
        this.finishedAt = finishedAt;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getScore() {
        return score;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public int getPassMark() {
        return passMark;
    }

    public List<QuestionResult> getBreakdown() {
        return breakdown;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public int getPercentage() {
        // Guard against a division by zero for a quiz with no points.
        return maxScore == 0 ? 0 : (int) Math.round(score * 100.0 / maxScore);
    }

    public boolean isPassed() {
        return score >= passMark;
    }

    public String getFinishedLabel() {
        return finishedAt.format(STAMP);
    }
}
