package com.quiz.patterns.observer;

import com.quiz.model.QuizSession;

/**
 * Something that wants to be told when a quiz session changes.
 * <p>
 * The play screen, the segmented progress bar and the answered badge all
 * implement this interface and register themselves with the session. The
 * session keeps them in a list and calls {@link #onQuizEvent} on each one; it
 * never calls a screen method directly.
 */
public interface QuizObserver {
    void onQuizEvent(QuizSession session, QuizEvent event);
}
