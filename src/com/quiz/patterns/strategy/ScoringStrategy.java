package com.quiz.patterns.strategy;

import com.quiz.model.Answer;
import com.quiz.model.Question;

/**
 * How points are given to one answer.
 * <p>
 * This is the <b>Strategy</b> interface. A quiz holds one of these, and the
 * session asks it for the points of each question, so changing the grading
 * rule of a quiz is a matter of choosing a different object, not of editing
 * the scoring code.
 */
public interface ScoringStrategy {
    String getName();

    String getDescription();

    int scoreQuestion(Question question, Answer answer);
}
