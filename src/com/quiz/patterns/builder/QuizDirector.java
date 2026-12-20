package com.quiz.patterns.builder;

import com.quiz.model.Question;
import com.quiz.model.Quiz;
import com.quiz.patterns.strategy.ScoringStrategy;

import java.util.List;

/**
 * Runs the build steps in a fixed order.
 * <p>
 * The split is the usual one for the Builder pattern: the director knows
 * <i>which</i> steps to run and in what order, the builder knows <i>how</i>
 * each step is done. The builder screen creates one director and calls
 * {@link #buildQuiz} once, so the order of the calls exists in one place.
 */
public class QuizDirector {
    private final QuizBuilder builder;

    public QuizDirector(QuizBuilder builder) {
        this.builder = builder;
    }

    public Quiz buildQuiz(String id, String title, String description, List<Question> questions,
                          ScoringStrategy strategy, int timeLimitMinutes) {
        // Chained because each setter returns the builder.
        builder.setId(id)
                .setTitle(title)
                .setDescription(description)
                .setScoringStrategy(strategy)
                .setTimeLimitMinutes(timeLimitMinutes);
        for (Question question : questions) {
            builder.addQuestion(question);
        }
        return builder.build();
    }

    public Quiz buildQuickQuiz(String id, String title, List<Question> questions) {
        return buildQuiz(id, title, "Quick warm-up quiz.", questions, null, 5);
    }
}
