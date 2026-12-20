package com.quiz.model;

import com.quiz.patterns.observer.QuizEvent;
import com.quiz.patterns.observer.QuizObserver;
import com.quiz.patterns.singleton.QuizManager;
import com.quiz.patterns.singleton.ScoreManager;
import com.quiz.patterns.strategy.ScoringStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuizSession {
    private final Quiz quiz;
    private final String studentName;
    private final List<QuizObserver> observers = new ArrayList<>();
    private final Map<String, Answer> answers = new LinkedHashMap<>();
    private int currentIndex;
    private boolean finished;

    public QuizSession(Quiz quiz, String studentName) {
        this.quiz = quiz;
        this.studentName = studentName;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public String getStudentName() {
        return studentName;
    }

    public void addObserver(QuizObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(QuizObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(QuizEvent event) {
        // Iterate over a copy: an observer may remove itself while it is being told.
        for (QuizObserver observer : new ArrayList<>(observers)) {
            observer.onQuizEvent(this, event);
        }
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getQuestionCount() {
        return quiz.getQuestionCount();
    }

    public Question getCurrentQuestion() {
        return quiz.getQuestion(currentIndex);
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isFirstQuestion() {
        return currentIndex == 0;
    }

    public boolean isLastQuestion() {
        return currentIndex == quiz.getQuestionCount() - 1;
    }

    public void goTo(int index) {
        if (index < 0 || index >= quiz.getQuestionCount()) {
            return;
        }
        currentIndex = index;
        notifyObservers(QuizEvent.QUESTION_CHANGED);
    }

    public void next() {
        goTo(currentIndex + 1);
    }

    public void previous() {
        goTo(currentIndex - 1);
    }

    public void answer(Answer answer) {
        answers.put(getCurrentQuestion().getId(), answer);
        notifyObservers(QuizEvent.ANSWERED);
    }

    public Answer getAnswer(String questionId) {
        return answers.get(questionId);
    }

    public Answer getCurrentAnswer() {
        return answers.get(getCurrentQuestion().getId());
    }

    public boolean isAnswered(Question question) {
        return answers.containsKey(question.getId());
    }

    public int getAnsweredCount() {
        return answers.size();
    }

    public int getLiveScore() {
        ScoringStrategy strategy = quiz.getScoringStrategy();
        int score = 0;
        for (Question question : quiz.getQuestions()) {
            Answer answer = answers.get(question.getId());
            if (answer != null) {
                score += strategy.scoreQuestion(question, answer);
            }
        }
        return score;
    }

    // Leaving early still closes the session in the manager, but records no result.
    public void abandon() {
        finished = true;
        QuizManager.getInstance().endSession(this);
    }

    public QuizResult finish() {
        if (finished) {
            throw new IllegalStateException("This attempt has already finished.");
        }
        finished = true;

        ScoringStrategy strategy = quiz.getScoringStrategy();
        List<QuestionResult> breakdown = new ArrayList<>();
        int score = 0;

        for (Question question : quiz.getQuestions()) {
            Answer answer = answers.get(question.getId());
            // The strategy decides the points of this answer; the session only adds them up.
            int earned = answer == null ? 0 : strategy.scoreQuestion(question, answer);
            score += earned;
            breakdown.add(new QuestionResult(question, answer, earned));
        }

        QuizResult result = new QuizResult(quiz.getTitle(), studentName, score,
                quiz.getTotalPoints(), quiz.getPassMark(), breakdown, LocalDateTime.now());

        // The finished result goes straight to the score manager, the single store.
        ScoreManager.getInstance().record(result);
        QuizManager.getInstance().endSession(this);
        notifyObservers(QuizEvent.FINISHED);
        return result;
    }
}
