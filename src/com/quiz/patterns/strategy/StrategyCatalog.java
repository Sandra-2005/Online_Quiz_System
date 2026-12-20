package com.quiz.patterns.strategy;

import java.util.ArrayList;
import java.util.List;

/**
 * The list of strategies the builder screen offers, and a lookup by name.
 * <p>
 * The combo box shows names, so something has to turn the chosen name back
 * into an object; that is {@link #byName(String)}. Keeping the list here means
 * the screen does not have to know the concrete strategy classes.
 */
public final class StrategyCatalog {
    private StrategyCatalog() {
    }

    public static List<ScoringStrategy> all() {
        List<ScoringStrategy> strategies = new ArrayList<>();
        strategies.add(new AllOrNothingStrategy());
        strategies.add(new PartialCreditStrategy());
        strategies.add(new ForgivingTextStrategy());
        return strategies;
    }

    public static ScoringStrategy byName(String name) {
        for (ScoringStrategy strategy : all()) {
            if (strategy.getName().equalsIgnoreCase(name)) {
                return strategy;
            }
        }
        return new AllOrNothingStrategy();
    }
}
