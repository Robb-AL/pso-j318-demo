package model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomIntervalStrategyTest {

    private static final double TOLERANCE = 1e-9;
    private static final int DRAWS = 1000;

    @Test
    void shouldAlwaysReturnIntervalsWithinConfiguredMinAndMax() {
        SpawnIntervalStrategy strategy = new RandomIntervalStrategy(1.0, 3.0, new Random(42));

        for (int i = 0; i < DRAWS; i++) {
            double interval = strategy.nextInterval();
            assertTrue(interval >= 1.0, "L'intervallo non deve essere inferiore al minimo: " + interval);
            assertTrue(interval <= 3.0, "L'intervallo non deve superare il massimo: " + interval);
        }
    }

    @Test
    void shouldReturnIntervalsThatChangeOverTime() {
        SpawnIntervalStrategy strategy = new RandomIntervalStrategy(1.0, 3.0, new Random(42));

        Set<Double> distinctIntervals = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            distinctIntervals.add(strategy.nextInterval());
        }

        assertTrue(distinctIntervals.size() > 1, "Gli intervalli devono variare nel tempo.");
    }

    @Test
    void shouldReturnConstantIntervalWhenMinEqualsMax() {
        SpawnIntervalStrategy strategy = new RandomIntervalStrategy(2.0, 2.0, new Random(42));

        for (int i = 0; i < 10; i++) {
            assertEquals(2.0, strategy.nextInterval(), TOLERANCE);
        }
    }

    @Test
    void shouldExposeConfiguredBounds() {
        RandomIntervalStrategy strategy = new RandomIntervalStrategy(0.5, 4.0, new Random(1));

        assertEquals(0.5, strategy.getMinInterval(), TOLERANCE);
        assertEquals(4.0, strategy.getMaxInterval(), TOLERANCE);
    }

    @Test
    void shouldRejectNonPositiveMinInterval() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomIntervalStrategy(0.0, 3.0, new Random(1)));
    }

    @Test
    void shouldRejectMaxSmallerThanMin() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomIntervalStrategy(3.0, 1.0, new Random(1)));
    }

    @Test
    void shouldRejectNullRandom() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomIntervalStrategy(1.0, 3.0, null));
    }
}