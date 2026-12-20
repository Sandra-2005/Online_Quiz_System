package com.quiz.patterns.factory;

import com.quiz.model.QuestionType;
import com.quiz.model.ShortAnswerQuestion;

import java.util.List;

/**
 * Creates short answer questions. It takes both lists the question needs: the
 * accepted answers and the keywords used for partial credit.
 */
public class ShortAnswerQuestionFactory extends QuestionFactory {
    @Override
    public QuestionType getType() {
        return QuestionType.SHORT_ANSWER;
    }

    public ShortAnswerQuestion createQuestion(String prompt, int points,
                                              List<String> acceptedAnswers, List<String> keywords) {
        return new ShortAnswerQuestion(nextId(), prompt, points, acceptedAnswers, keywords);
    }
}
