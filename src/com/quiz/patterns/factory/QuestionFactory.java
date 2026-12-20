package com.quiz.patterns.factory;

import com.quiz.model.QuestionType;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Base class of the three question factories.
 * <p>
 * It holds the part that is the same for all of them: the counter used to
 * build question ids, and the type each factory produces. The subclasses only
 * implement their own {@code createQuestion}, which is the <b>Factory Method</b> of
 * this project.
 * <p>
 * The id counter lives in the factory, not in the question, so a question
 * never has to think about its own id.
 */
public abstract class QuestionFactory {
    private final AtomicInteger counter = new AtomicInteger();

    public abstract QuestionType getType();

    protected String nextId() {
        // Two letters of the type, so ids read MC-1, TR-2, SH-3.
        String prefix = getType().name().substring(0, 2);
        return prefix + "-" + counter.incrementAndGet();
    }

    public String getDisplayName() {
        return getType().getLabel();
    }
}
