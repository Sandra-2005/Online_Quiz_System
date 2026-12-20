package com.quiz.patterns.strategy;

import com.quiz.model.Answer;
import com.quiz.model.Question;
import com.quiz.model.ShortAnswerQuestion;
import com.quiz.model.TextAnswer;

import java.util.List;

/**
 * Gives full points when a typed answer contains the expected answer, even if
 * the student wrote extra words around it. Useful when the answer is a term
 * such as "strategy" and the student writes "the strategy pattern".
 */
public class ForgivingTextStrategy implements ScoringStrategy {
    @Override
    public String getName() {
        return "Forgiving text";
    }

    @Override
    public String getDescription() {
        return "Typed answers count when they contain the expected answer, extra words allowed.";
    }

    @Override
    public int scoreQuestion(Question question, Answer answer) {
        if (answer == null) {
            return 0;
        }
        if (question.isCorrect(answer)) {
            return question.getPoints();
        }
        if (question instanceof ShortAnswerQuestion && answer instanceof TextAnswer) {
            List<String> accepted = ((ShortAnswerQuestion) question).getAcceptedAnswers();
            String given = ShortAnswerQuestion.normalize(((TextAnswer) answer).getText());
            for (String expected : accepted) {
                String normalized = ShortAnswerQuestion.normalize(expected);
                if (!normalized.isEmpty() && given.contains(normalized)) {
                    return question.getPoints();
                }
            }
        }
        return 0;
    }
}
