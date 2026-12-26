package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class StarbitSpawnerTest {

    private static final double TOLERANCE = 1e-6;
    private static final double GROUND_Y = 400.0;
    private static final double STARBIT_SIZE = 18.0;
    private static final double SPAWN_Y = 40.0;
    private static final double HORIZONTAL_RANGE = 400.0;

    private Player player;
    private LevelModel model;
    private ObstacleCreator creator;

    @BeforeEach
    void setUp() {
        player = new Player(1000.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        creator = new StarbitCreator(-60.0, 140.0, GROUND_Y);
    }

    /** Strategia finta che restituisce intervalli prefissati, per test deterministici. */
    private static SpawnIntervalStrategy fixedIntervals(Double... intervals) {
        Deque<Double> queue = new ArrayDeque<>(Arrays.asList(intervals));
        return () -> queue.size() > 1 ? queue.poll() : queue.peek();
    }

    private StarbitSpawner newSpawner(SpawnIntervalStrategy strategy) {
        return new StarbitSpawner(creator, strategy, new Random(7),
                STARBIT_SIZE, SPAWN_Y, HORIZONTAL_RANGE);
    }

    @Test
    void shouldNotSpawnBeforeIntervalHasElapsed() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(2.0));

        spawner.update(model, 1.0);
        spawner.update(model, 0.9);

        assertTrue(model.getObstacles().isEmpty(), "Nessun frammento prima della scadenza dell'intervallo.");
    }

    @Test
    void shouldSpawnExactlyOneStarbitWhenIntervalElapses() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(2.0));

        spawner.update(model, 1.0);
        spawner.update(model, 1.0);

        assertEquals(1, model.getObstacles().size());
        Obstacle spawned = model.getObstacles().get(0);
        assertInstanceOf(Starbit.class, spawned);
        assertEquals(SPAWN_Y, spawned.getY(), TOLERANCE);
        assertEquals(STARBIT_SIZE, spawned.getWidth(), TOLERANCE);
        assertEquals(STARBIT_SIZE, spawned.getHeight(), TOLERANCE);
    }

    @Test
    void shouldAskStrategyForNewIntervalAfterEachSpawn() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(1.0, 2.0, 0.5));

        spawner.update(model, 1.0);   // t = 1.0 -> primo frammento, prossimo intervallo 2.0
        assertEquals(1, model.getObstacles().size());
        assertEquals(2.0, spawner.getNextInterval(), TOLERANCE);

        spawner.update(model, 1.5);   // t = 2.5 -> ancora nessun nuovo frammento
        assertEquals(1, model.getObstacles().size());

        spawner.update(model, 0.5);   // t = 3.0 -> secondo frammento, prossimo intervallo 0.5
        assertEquals(2, model.getObstacles().size());
        assertEquals(0.5, spawner.getNextInterval(), TOLERANCE);
    }

    @Test
    void shouldSpawnMultipleStarbitsWhenDeltaCoversSeveralIntervals() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(1.0));

        spawner.update(model, 3.0);

        assertEquals(3, model.getObstacles().size());
    }

    @Test
    void shouldIgnoreNonPositiveDeltaTime() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(1.0));

        spawner.update(model, 0.0);
        spawner.update(model, -5.0);

        assertTrue(model.getObstacles().isEmpty());
    }

    @Test
    void shouldSpawnStarbitsNearPlayerAndInsideWorld() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(0.1));

        spawner.update(model, 10.0);

        assertFalse(model.getObstacles().isEmpty());
        for (Obstacle obstacle : model.getObstacles()) {
            assertTrue(obstacle.getX() >= player.getX() - HORIZONTAL_RANGE - TOLERANCE);
            assertTrue(obstacle.getX() <= player.getX() + HORIZONTAL_RANGE + TOLERANCE);
            assertTrue(obstacle.getX() >= 0.0);
            assertTrue(obstacle.getX() <= model.getWorldWidth() - STARBIT_SIZE);
        }
    }

    @Test
    void shouldClampSpawnPositionToWorldBounds() {
        player.setX(0.0);
        StarbitSpawner spawner = newSpawner(fixedIntervals(0.1));

        spawner.update(model, 10.0);

        for (Obstacle obstacle : model.getObstacles()) {
            assertTrue(obstacle.getX() >= 0.0, "Il frammento non deve comparire fuori dal mondo.");
        }
    }

    @Test
    void shouldUseNewStrategyAfterItIsSwapped() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(1.0));

        spawner.update(model, 1.0);   // primo frammento, prossimo intervallo 1.0
        spawner.setIntervalStrategy(fixedIntervals(5.0));
        spawner.update(model, 1.0);   // secondo frammento, ora il prossimo arriva dalla nuova strategia
        assertEquals(2, model.getObstacles().size());
        assertEquals(5.0, spawner.getNextInterval(), TOLERANCE);

        spawner.update(model, 4.0);
        assertEquals(2, model.getObstacles().size());
    }

    @Test
    void shouldKeepSpawnFrequencyWithinConfiguredBoundsOverLongSession() {
        double min = 1.0;
        double max = 3.0;
        double sessionLength = 120.0;
        double tick = 1.0 / 60.0;
        StarbitSpawner spawner = newSpawner(new RandomIntervalStrategy(min, max, new Random(123)));

        for (double t = 0.0; t < sessionLength; t += tick) {
            spawner.update(model, tick);
        }

        int spawned = model.getObstacles().size();
        assertTrue(spawned >= Math.floor(sessionLength / max), "Troppo pochi frammenti: " + spawned);
        assertTrue(spawned <= Math.ceil(sessionLength / min), "Troppi frammenti: " + spawned);
    }

    @Test
    void shouldRejectNullCreatorOrStrategy() {
        assertThrows(IllegalArgumentException.class,
                () -> new StarbitSpawner(null, fixedIntervals(1.0), new Random(1),
                        STARBIT_SIZE, SPAWN_Y, HORIZONTAL_RANGE));
        assertThrows(IllegalArgumentException.class,
                () -> new StarbitSpawner(creator, null, new Random(1),
                        STARBIT_SIZE, SPAWN_Y, HORIZONTAL_RANGE));
    }
    @Test
    void shouldResetElapsedTimeAndNextIntervalOnReset() {
        StarbitSpawner spawner = newSpawner(fixedIntervals(2.0, 4.0));
        spawner.update(model, 1.5);

        spawner.reset();
        spawner.update(model, 2.0);

        assertEquals(0, model.getObstacles().size());
        spawner.update(model, 2.0);
        assertEquals(1, model.getObstacles().size());
    }

}