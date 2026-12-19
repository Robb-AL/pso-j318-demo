package model;

import java.util.Random;

/**
 * Strategia concreta: restituisce un intervallo casuale, distribuito
 * uniformemente tra un minimo e un massimo (letti da GameConfig),
 * così che i frammenti cadano con frequenza variabile ma sempre entro i limiti.
 */
public class RandomIntervalStrategy implements SpawnIntervalStrategy {
    private final double minInterval;
    private final double maxInterval;
    private final Random random;

    public RandomIntervalStrategy(double minInterval, double maxInterval, Random random) {
        if (minInterval <= 0.0) {
            throw new IllegalArgumentException("L'intervallo minimo deve essere maggiore di zero.");
        }
        if (maxInterval < minInterval) {
            throw new IllegalArgumentException("L'intervallo massimo non può essere inferiore al minimo.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Il generatore di numeri casuali non può essere null.");
        }
        this.minInterval = minInterval;
        this.maxInterval = maxInterval;
        this.random = random;
    }

    @Override
    public double nextInterval() {
        // nextDouble() è in [0, 1): il risultato resta sempre in [min, max]
        return minInterval + random.nextDouble() * (maxInterval - minInterval);
    }

    public double getMinInterval() {
        return minInterval;
    }

    public double getMaxInterval() {
        return maxInterval;
    }
}