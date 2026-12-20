package com.quiz.patterns.strategy;

import com.quiz.model.Answer;
import com.quiz.model.Question;

/**
 * Full points for a correct answer, zero otherwise. This is the strictest of
 * the three strategies and the default of a new quiz.
 */
public class AllOrNothingStrategy implements ScoringStrategy {
    @Override
    public String getName() {
        return "All or nothing";
    }

    @Override
    public String getDescription() {
        return "Full points for a correct answer, zero otherwise.";
    }

    @Override
    public int scoreQuestion(Question question, Answer answer) {
        if (answer == null) {
            return 0;
        }
        return question.isCorrect(answer) ? question.getPoints() : 0;
    }
}
