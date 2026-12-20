package com.quiz.patterns.singleton;

import com.quiz.model.QuizResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The single store of finished results.
 * <p>
 * The second <b>Singleton</b> of the project. The result screen writes a
 * result, the home screen reads the last three for the summary card, and both
 * must be looking at the same list.
 * <p>
 * This one is created lazily on the first call instead of at class load, to
 * show the other common way of writing a singleton. The method is
 * synchronized so two threads cannot create two instances.
 */
public final class ScoreManager {
    // Not created yet: the first call to getInstance() does it.
    private static ScoreManager instance;

    private final List<QuizResult> results = new ArrayList<>();

    private ScoreManager() {
    }

    // synchronized: two threads cannot both get past the null check.
    public static synchronized ScoreManager getInstance() {
        if (instance == null) {
            instance = new ScoreManager();
        }
        return instance;
    }

    public void record(QuizResult result) {
        results.add(result);
    }

    public List<QuizResult> getResults() {
        return Collections.unmodifiableList(new ArrayList<>(results));
    }

    public List<QuizResult> getRecentResults(int limit) {
        // Work on a copy so the stored order is not reversed.
        List<QuizResult> copy = new ArrayList<>(results);
        Collections.reverse(copy);
        if (copy.size() > limit) {
            return copy.subList(0, limit);
        }
        return copy;
    }

    public List<QuizResult> getResultsFor(String studentName) {
        List<QuizResult> mine = new ArrayList<>();
        for (QuizResult result : results) {
            if (result.getStudentName().equalsIgnoreCase(studentName)) {
                mine.add(result);
            }
        }
        return mine;
    }

    public int getAttemptCount() {
        return results.size();
    }

    public double getAveragePercentage() {
        if (results.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (QuizResult result : results) {
            total += result.getPercentage();
        }
        return total / (double) results.size();
    }

    public QuizResult getBestResult() {
        QuizResult best = null;
        for (QuizResult result : results) {
            if (best == null || result.getPercentage() > best.getPercentage()) {
                best = result;
            }
        }
        return best;
    }
}
