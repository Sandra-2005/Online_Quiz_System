package com.quiz.patterns.singleton;

import com.quiz.model.Quiz;
import com.quiz.model.QuizSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The single store of every quiz in the application.
 * <p>
 * This is the <b>Singleton</b> pattern, and it is one of the two patterns the
 * project brief asks for. A quiz created in the builder screen has to be
 * visible on the home screen and startable from it; those are different
 * objects, so the data cannot live inside a screen. Keeping one instance that
 * everyone asks for solves that, and it also means the quiz ids come from one
 * counter instead of three.
 * <p>
 * The instance is created when the class is loaded, which is thread safe
 * without any synchronization, and the constructor is private so no other
 * class can create a second one.
 */
public final class QuizManager {
    // Built once, when the class is first loaded. Final, so it cannot be replaced.
    private static final QuizManager INSTANCE = new QuizManager();

    // LinkedHashMap keeps the quizzes in the order they were added.
    private final Map<String, Quiz> quizzes = new LinkedHashMap<>();
    private final Map<QuizSession, String> activeSessions = new HashMap<>();
    private int quizCounter;

    // Private: the only way to reach the object is getInstance().
    private QuizManager() {
    }

    // The single door to the instance, called from every screen that needs quizzes.
    public static QuizManager getInstance() {
        return INSTANCE;
    }

    public String newQuizId() {
        quizCounter++;
        return "QUIZ-" + quizCounter;
    }

    public void addQuiz(Quiz quiz) {
        quizzes.put(quiz.getId(), quiz);
    }

    public void removeQuiz(String quizId) {
        quizzes.remove(quizId);
    }

    public List<Quiz> getQuizzes() {
        return Collections.unmodifiableList(new ArrayList<>(quizzes.values()));
    }

    public Quiz findQuiz(String quizId) {
        return quizzes.get(quizId);
    }

    public int getQuizCount() {
        return quizzes.size();
    }

    public QuizSession startQuiz(String quizId, String studentName) {
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null) {
            throw new IllegalArgumentException("No quiz with id " + quizId);
        }
        QuizSession session = new QuizSession(quiz, studentName);
        activeSessions.put(session, quizId);
        return session;
    }

    public void endSession(QuizSession session) {
        activeSessions.remove(session);
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }
}
