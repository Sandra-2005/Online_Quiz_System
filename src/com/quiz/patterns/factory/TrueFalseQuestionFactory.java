package com.quiz.patterns.factory;

import com.quiz.model.QuestionType;
import com.quiz.model.TrueFalseQuestion;

/**
 * Creates true / false questions. Like the other two factories it hides the
 * constructor of the question class and supplies the next id.
 */
public class TrueFalseQuestionFactory extends QuestionFactory {
    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    public TrueFalseQuestion createQuestion(String prompt, int points, boolean correctValue) {
        return new TrueFalseQuestion(nextId(), prompt, points, correctValue);
    }
}
