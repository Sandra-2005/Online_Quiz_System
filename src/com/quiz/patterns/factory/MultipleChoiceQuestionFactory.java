package com.quiz.patterns.factory;

import com.quiz.model.MultipleChoiceQuestion;
import com.quiz.model.QuestionType;

import java.util.List;

/**
 * Creates multiple choice questions and gives them their id. The constructor
 * of {@link com.quiz.model.MultipleChoiceQuestion} is called here and nowhere
 * else, so all multiple choice questions are built the same way.
 */
public class MultipleChoiceQuestionFactory extends QuestionFactory {
    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    public MultipleChoiceQuestion createQuestion(String prompt, int points, List<String> options, int correctIndex) {
        return new MultipleChoiceQuestion(nextId(), prompt, points, options, correctIndex);
    }
}
