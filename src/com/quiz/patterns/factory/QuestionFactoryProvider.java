package com.quiz.patterns.factory;

import com.quiz.model.QuestionType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Keeps one factory per question type and hands it out by type.
 * <p>
 * The registry is the reason the builder screen can say "make a question of
 * the type selected in the combo box" without a chain of if-statements, and
 * the reason a new question type only needs one {@code register} call. The
 * three short methods at the bottom are there so the rest of the code can ask
 * for a specific factory without casting.
 */
public final class QuestionFactoryProvider {
    private static final Map<QuestionType, QuestionFactory> REGISTRY = new EnumMap<>(QuestionType.class);

    // Runs once, when the class is loaded, so the map is ready before first use.
    static {
        register(new MultipleChoiceQuestionFactory());
        register(new TrueFalseQuestionFactory());
        register(new ShortAnswerQuestionFactory());
    }

    private QuestionFactoryProvider() {
    }

    public static void register(QuestionFactory factory) {
        REGISTRY.put(factory.getType(), factory);
    }

    public static QuestionFactory forType(QuestionType type) {
        // One map read instead of a switch over the type.
        QuestionFactory factory = REGISTRY.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for " + type);
        }
        return factory;
    }

    public static MultipleChoiceQuestionFactory multipleChoice() {
        return (MultipleChoiceQuestionFactory) forType(QuestionType.MULTIPLE_CHOICE);
    }

    public static TrueFalseQuestionFactory trueFalse() {
        return (TrueFalseQuestionFactory) forType(QuestionType.TRUE_FALSE);
    }

    public static ShortAnswerQuestionFactory shortAnswer() {
        return (ShortAnswerQuestionFactory) forType(QuestionType.SHORT_ANSWER);
    }
}
