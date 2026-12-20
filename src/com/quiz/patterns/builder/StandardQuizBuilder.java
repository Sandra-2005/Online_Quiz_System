package com.quiz.patterns.builder;

import com.quiz.model.Question;
import com.quiz.model.Quiz;
import com.quiz.patterns.strategy.AllOrNothingStrategy;
import com.quiz.patterns.strategy.ScoringStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * The concrete <b>Builder</b>. It keeps the quiz parts as fields with sensible
 * defaults, lets the caller set them one at a time, and finally produces the
 * immutable {@link com.quiz.model.Quiz} in {@link #build()}.
 * <p>
 * The checking is done in {@code build()} rather than in each setter, so a
 * half-filled builder can exist while the user is typing, and an invalid quiz
 * can never be created.
 */
public class StandardQuizBuilder implements QuizBuilder {
    private String id = "QUIZ-0";
    private String title = "";
    private String description = "";
    private ScoringStrategy scoringStrategy = new AllOrNothingStrategy();
    private int timeLimitMinutes = 10;
    private final List<Question> questions = new ArrayList<>();

    @Override
    public QuizBuilder setId(String id) {
        // each setter hands the builder back, which is what allows the chained calls
        this.id = id;
        return this;
    }

    @Override
    public QuizBuilder setTitle(String title) {
        this.title = title == null ? "" : title.trim();
        return this;
    }

    @Override
    public QuizBuilder setDescription(String description) {
        this.description = description == null ? "" : description.trim();
        return this;
    }

    @Override
    public QuizBuilder setScoringStrategy(ScoringStrategy strategy) {
        if (strategy != null) {
            this.scoringStrategy = strategy;
        }
        return this;
    }

    @Override
    public QuizBuilder setTimeLimitMinutes(int minutes) {
        this.timeLimitMinutes = Math.max(1, minutes);
        return this;
    }

    @Override
    public QuizBuilder addQuestion(Question question) {
        if (question != null) {
            questions.add(question);
        }
        return this;
    }

    @Override
    // All the validation happens here, once, instead of in every setter.
    public Quiz build() {
        if (title.isEmpty()) {
            throw new IllegalStateException("The quiz needs a title.");
        }
        if (questions.isEmpty()) {
            throw new IllegalStateException("Add at least one question first.");
        }
        return new Quiz(id, title, description, questions, scoringStrategy, timeLimitMinutes);
    }
}
