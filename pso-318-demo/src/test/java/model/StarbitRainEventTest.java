package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class StarbitRainEventTest {

    private static final double GROUND_Y = 400.0;
    private static final double TICK = 0.25;

    // 10 secondi di pausa, 4 di pioggia: piove in [10, 14), [24, 28), [38, 42)...
    private static final double TIME_BETWEEN_RAINS = 10.0;
    private static final double RAIN_DURATION = 4.0;

    // caduta normale: 1 frammento al secondo; pioggia: 4 al secondo
    private static final SpawnIntervalStrategy NORMAL = () -> 1.0;
    private static final double MULTIPLIER = 4.0;

    private LevelModel model;
    private CountingStarbitCreator creator;
    private StarbitSpawner spawner;
    private StarbitRainEvent rainEvent;

    /** Conta i frammenti comparsi, anche quelli già spariti dalla mappa. */
    private static class CountingStarbitCreator extends StarbitCreator {
        private int spawned;

        CountingStarbitCreator() {
            super(-60.0, 140.0, GROUND_Y);
        }

        @Override
        protected Obstacle createObstacle(double x, double y, double width, double height) {
            spawned++;
            return super.createObstacle(x, y, width, height);
        }
    }

    @BeforeEach
    void setUp() {
        Player player = new Player(1000.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        creator = new CountingStarbitCreator();
        spawner = new StarbitSpawner(creator, NORMAL, new Random(7), 18.0, 40.0, 400.0);
        rainEvent = new StarbitRainEvent(spawner, NORMAL, new RainIntervalStrategy(NORMAL, MULTIPLIER),
                TIME_BETWEEN_RAINS, RAIN_DURATION);
        model.setStarbitSpawner(spawner);
        model.setStarbitRainEvent(rainEvent);
    }

    private void play(double seconds) {
        for (double t = 0.0; t < seconds; t += TICK) {
            model.update(TICK);
        }
    }

    private int starbitsSpawnedIn(double seconds) {
        int before = creator.spawned;
        play(seconds);
        return creator.spawned - before;
    }

    // --- Criterio 1: l'evento si attiva periodicamente ---

    @Test
    void shouldNotRainAtTheBeginningOfTheSession() {
        assertFalse(rainEvent.isActive());

        play(TIME_BETWEEN_RAINS - TICK);

        assertFalse(rainEvent.isActive(), "Prima della scadenza della pausa non deve piovere.");
    }

    @Test
    void shouldStartRainWhenPauseHasElapsed() {
        play(TIME_BETWEEN_RAINS);

        assertTrue(rainEvent.isActive());
    }

    @Test
    void shouldStopRainAfterItsDuration() {
        play(TIME_BETWEEN_RAINS + RAIN_DURATION - TICK);
        assertTrue(rainEvent.isActive(), "La pioggia deve durare per tutta la durata configurata.");

        play(TICK);
        assertFalse(rainEvent.isActive());
    }

    @Test
    void shouldRepeatRainPeriodicallyDuringSession() {
        int rains = 0;
        boolean wasActive = false;
        for (double t = 0.0; t < 3 * (TIME_BETWEEN_RAINS + RAIN_DURATION); t += TICK) {
            model.update(TICK);
            if (rainEvent.isActive() && !wasActive) {
                rains++;
            }
            wasActive = rainEvent.isActive();
        }

        assertEquals(3, rains, "In tre periodi completi deve piovere tre volte.");
    }

    // --- Criterio 2: durante l'evento la frequenza è superiore a quella normale ---

    @Test
    void shouldSpawnMoreFrequentlyDuringRain() {
        double normalFrequency = starbitsSpawnedIn(TIME_BETWEEN_RAINS) / TIME_BETWEEN_RAINS;
        double rainFrequency = starbitsSpawnedIn(RAIN_DURATION) / RAIN_DURATION;

        assertEquals(1.0, normalFrequency, 1e-9);
        assertEquals(4.0, rainFrequency, 1e-9);
    }

    // --- Criterio 3: al termine la frequenza torna normale ---

    @Test
    void shouldReturnToNormalFrequencyAfterRain() {
        int beforeRain = starbitsSpawnedIn(TIME_BETWEEN_RAINS);
        int duringRain = starbitsSpawnedIn(RAIN_DURATION);
        int afterRain = starbitsSpawnedIn(TIME_BETWEEN_RAINS);

        assertTrue(duringRain > beforeRain, "La pioggia deve esserci stata: " + duringRain);
        assertEquals(beforeRain, afterRain, "Dopo la pioggia la frequenza deve tornare quella di prima.");
    }

    // --- Pausa e casi limite ---

    @Test
    void shouldNotAdvanceRainTimerWhilePaused() {
        play(TIME_BETWEEN_RAINS - TICK);
        model.pause();
        play(100.0);
        assertFalse(rainEvent.isActive(), "In pausa il timer della pioggia deve restare fermo.");

        model.resume();
        play(TICK);
        assertTrue(rainEvent.isActive());
    }

    @Test
    void shouldIgnoreNonPositiveDeltaTime() {
        rainEvent.update(TIME_BETWEEN_RAINS - TICK);
        rainEvent.update(0.0);
        rainEvent.update(-5.0);
        rainEvent.update(TICK);

        assertTrue(rainEvent.isActive());
    }

    @Test
    void shouldRejectInvalidArguments() {
        SpawnIntervalStrategy rain = new RainIntervalStrategy(NORMAL, MULTIPLIER);

        assertThrows(IllegalArgumentException.class, () -> new StarbitRainEvent(null, NORMAL, rain, 10.0, 4.0));
        assertThrows(IllegalArgumentException.class, () -> new StarbitRainEvent(spawner, null, rain, 10.0, 4.0));
        assertThrows(IllegalArgumentException.class, () -> new StarbitRainEvent(spawner, NORMAL, null, 10.0, 4.0));
        assertThrows(IllegalArgumentException.class, () -> new StarbitRainEvent(spawner, NORMAL, rain, 0.0, 4.0));
        assertThrows(IllegalArgumentException.class, () -> new StarbitRainEvent(spawner, NORMAL, rain, 10.0, 0.0));
    }
}
