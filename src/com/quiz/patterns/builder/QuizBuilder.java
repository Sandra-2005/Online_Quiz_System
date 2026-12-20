package com.quiz.patterns.builder;

import com.quiz.model.Question;
import com.quiz.model.Quiz;
import com.quiz.patterns.strategy.ScoringStrategy;

/**
 * The steps used to assemble a quiz.
 * <p>
 * Every method returns the builder itself, which is what allows the director
 * to chain the calls. The interface is what the director talks to, so a
 * different kind of quiz (for example a timed exam with sections) could be
 * added later as another implementation without touching the director.
 */
public interface QuizBuilder {
    QuizBuilder setTitle(String title);

    QuizBuilder setDescription(String description);

    QuizBuilder setScoringStrategy(ScoringStrategy strategy);

    QuizBuilder setTimeLimitMinutes(int minutes);

    QuizBuilder addQuestion(Question question);

    QuizBuilder setId(String id);

    Quiz build();
}
