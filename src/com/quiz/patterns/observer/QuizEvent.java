package com.quiz.patterns.observer;

/**
 * The three things an observer can be told about: the student moved to
 * another question, answered the current one, or finished the attempt.
 */
public enum QuizEvent {
    QUESTION_CHANGED,
    ANSWERED,
    FINISHED
}
