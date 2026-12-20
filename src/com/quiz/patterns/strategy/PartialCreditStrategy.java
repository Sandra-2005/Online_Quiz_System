package com.quiz.patterns.strategy;

import com.quiz.model.Answer;
import com.quiz.model.Question;
import com.quiz.model.ShortAnswerQuestion;
import com.quiz.model.TextAnswer;

import java.util.List;

/**
 * Gives part of the points when a typed answer contains some of the keywords
 * of the question. The share is the number of keywords found divided by the
 * number of keywords, so an answer with two of four keywords earns half the
 * points.
 * <p>
 * This strategy only has something to add for short answer questions; for the
 * other two types it falls back to the same rule as all-or-nothing.
 */
public class PartialCreditStrategy implements ScoringStrategy {
    @Override
    public String getName() {
        return "Partial credit";
    }

    @Override
    public String getDescription() {
        return "Short answers earn a share of the points for each keyword they contain.";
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
            List<String> keywords = ((ShortAnswerQuestion) question).getKeywords();
            if (keywords.isEmpty()) {
                return 0;
            }
            String given = ShortAnswerQuestion.normalize(((TextAnswer) answer).getText());
            int found = 0;
            for (String keyword : keywords) {
                if (given.contains(ShortAnswerQuestion.normalize(keyword))) {
                    found++;
                }
            }
            // Round the share so a question keeps its integer points.
            return (int) Math.round(question.getPoints() * (found / (double) keywords.size()));
        }
        return 0;
    }
}
