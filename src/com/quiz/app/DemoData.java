package com.quiz.app;

import com.quiz.model.Question;
import com.quiz.patterns.builder.QuizDirector;
import com.quiz.patterns.builder.StandardQuizBuilder;
import com.quiz.patterns.factory.QuestionFactoryProvider;
import com.quiz.patterns.singleton.QuizManager;
import com.quiz.patterns.strategy.AllOrNothingStrategy;
import com.quiz.patterns.strategy.PartialCreditStrategy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class DemoData {
    private DemoData() {
    }

    public static void seed() {
        QuizManager manager = QuizManager.getInstance();
        // Seeding runs once; if a quiz already exists the data is left alone.
        if (manager.getQuizCount() > 0) {
            return;
        }

        List<Question> warmUp = new ArrayList<>();
        warmUp.add(QuestionFactoryProvider.multipleChoice().createQuestion(
                "Which pattern guarantees that only one instance of a class can exist?",
                2, Arrays.asList("Factory", "Singleton", "Observer", "Builder"), 1));
        warmUp.add(QuestionFactoryProvider.trueFalse().createQuestion(
                "A factory hides from the caller which concrete class is created.", 1, true));
        warmUp.add(QuestionFactoryProvider.multipleChoice().createQuestion(
                "Which pattern notifies many objects when one object changes?",
                2, Arrays.asList("Builder", "Strategy", "Observer", "Singleton"), 2));
        warmUp.add(QuestionFactoryProvider.shortAnswer().createQuestion(
                "Name the pattern that lets you swap an algorithm at runtime.",
                2, Arrays.asList("strategy", "strategy pattern"),
                Arrays.asList("strategy", "algorithm")));
        warmUp.add(QuestionFactoryProvider.trueFalse().createQuestion(
                "The builder pattern builds an object step by step.", 1, true));

        QuizDirector director = new QuizDirector(new StandardQuizBuilder());
        manager.addQuiz(director.buildQuiz(manager.newQuizId(), "Design Patterns Warm-up",
                "",
                warmUp, new AllOrNothingStrategy(), 5));

        List<Question> basics = new ArrayList<>();
        basics.add(QuestionFactoryProvider.multipleChoice().createQuestion(
                "What does JVM stand for?",
                2, Arrays.asList("Java Virtual Machine", "Java Verified Module",
                        "Just Virtual Memory", "Java Variable Manager"), 0));
        basics.add(QuestionFactoryProvider.trueFalse().createQuestion(
                "One interface in Java can be implemented by many classes.", 1, true));
        basics.add(QuestionFactoryProvider.shortAnswer().createQuestion(
                "Which Java keyword creates a new object?",
                1, Arrays.asList("new"), Arrays.asList("new")));
        basics.add(QuestionFactoryProvider.multipleChoice().createQuestion(
                "Which collection keeps the order in which items were added?",
                2, Arrays.asList("HashSet", "HashMap", "ArrayList", "TreeSet"), 2));

        QuizDirector secondDirector = new QuizDirector(new StandardQuizBuilder());
        manager.addQuiz(secondDirector.buildQuiz(manager.newQuizId(), "Java & OOP Basics",
                "",
                basics, new PartialCreditStrategy(), 8));
    }
}
