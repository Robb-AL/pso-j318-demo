package model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RainIntervalStrategyTest {

    private static final double TOLERANCE = 1e-9;

    @Test
    void shouldDivideNormalIntervalByMultiplier() {
        SpawnIntervalStrategy rain = new RainIntervalStrategy(() -> 3.0, 2.0);

        assertEquals(1.5, rain.nextInterval(), TOLERANCE);
    }

    @Test
    void shouldKeepRainIntervalsVariableAndWithinScaledBounds() {
        SpawnIntervalStrategy normal = new RandomIntervalStrategy(1.0, 3.0, new Random(42));
        SpawnIntervalStrategy rain = new RainIntervalStrategy(normal, 2.0);

        double first = rain.nextInterval();
        boolean changed = false;
        for (int i = 0; i < 1000; i++) {
            double interval = rain.nextInterval();
            assertTrue(interval >= 0.5 && interval <= 1.5, "Intervallo fuori dai limiti: " + interval);
            changed |= Math.abs(interval - first) > TOLERANCE;
        }
        assertTrue(changed, "Anche durante la pioggia gli intervalli devono variare.");
    }

    @Test
    void shouldRejectNullNormalStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new RainIntervalStrategy(null, 2.0));
    }

    @Test
    void shouldRejectMultiplierNotGreaterThanOne() {
        assertThrows(IllegalArgumentException.class, () -> new RainIntervalStrategy(() -> 1.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new RainIntervalStrategy(() -> 1.0, 0.5));
    }
}
