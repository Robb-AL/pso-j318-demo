package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LevelModelTest {

    private static final double tolerance = 0.0001;
    private Player player;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        // Terreno a y = 400.0; cubo di 32x32 appoggiato sopra (y = 368.0 -> base a 400.0)
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(
                player,
                400.0,   // groundY
                200.0,   // moveSpeed (px/s)
                300.0,   // jumpImpulse (px/s)
                800.0    // gravity (px/s^2)
        );
    }

    @Test
    void shouldMovePlayerContinuouslyRightAndStopWhenReleased() {
        model.setMovingRight(true);
        model.update(0.5); // +100.0 px

        assertEquals(200.0, player.getX(), tolerance);

        model.setMovingRight(false);
        model.update(0.5); // fermo -> +0.0 px

        assertEquals(200.0, player.getX(), tolerance);
    }

    @Test
    void shouldMovePlayerContinuouslyLeft() {
        model.setMovingLeft(true);
        model.update(0.25); // -50.0 px

        assertEquals(50.0, player.getX(), tolerance);
    }

    @Test
    void shouldStopHorizontalMovementWhenBothLeftAndRightArePressed() {
        model.setMovingLeft(true);
        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(100.0, player.getX(), tolerance);
    }

    @Test
    void shouldLandBackOnGroundAfterJumpThroughAirborneCollision() {
        model.jumpPlayer();
        assertInstanceOf(AirborneState.class, player.getState());

        for (int i = 0; i < 20; i++) {
            model.update(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getState());
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(400.0 - player.getHeight(), player.getY(), tolerance);
    }


    @Test
    void shouldJumpAndLandBackOnGroundWithoutSinking() {
        model.jumpPlayer();
        assertInstanceOf(AirborneState.class, player.getState());

        // Simula diversi tick fino alla ricaduta oltre groundY
        for (int i = 0; i < 20; i++) {
            model.update(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getState());
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(400.0 - player.getHeight(), player.getY(), tolerance);
    }

    @Test
    void shouldNotifyRegisteredListenersOnUpdate() {
        AtomicInteger notifications = new AtomicInteger(0);
        model.addListener(updatedModel -> notifications.incrementAndGet());

        model.update(0.1);
        model.update(0.1);

        assertEquals(2, notifications.get());
    }
    @Test
    void shouldReducePlayerHealthByOneWhenCollidingWithCarnivorousPlant() {
        ObstacleCreator plantCreator = new CarnivorousPlantCreator();
        plantCreator.spawnObstacle(model, 180.0, 368.0, 32.0, 32.0);

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(3, player.getHealth());
    }

    @Test
    void shouldNotReducePlayerHealthWhenNotTouchingCarnivorousPlant() {
        ObstacleCreator plantCreator = new CarnivorousPlantCreator();
        plantCreator.spawnObstacle(model, 300.0, 368.0, 32.0, 32.0);

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(4, player.getHealth());
    }


    @Test
    void shouldReturnRequiredStarbitsForCurrentLevel() {
        model.setRequiredStarbits(20);

        assertEquals(20, model.getRequiredStarbits());
    }

    @Test
    void shouldNotifyListenersWhenRequiredStarbitsChanges() {
        AtomicInteger notifications = new AtomicInteger(0);

        model.addListener(updatedModel -> notifications.incrementAndGet());

        model.setRequiredStarbits(20);

        assertEquals(1, notifications.get());
    }

    @Test
    void shouldNotMovePlayerBeyondLeftWorldBoundary() {
        player.setX(0.0);

        model.setMovingLeft(true);
        model.update(0.5);

        assertEquals(0.0, player.getX(), tolerance);
    }

    @Test
    void shouldNotMovePlayerBeyondRightWorldBoundary() {
        player.setX(model.getWorldWidth() - player.getWidth());

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(
                model.getWorldWidth() - player.getWidth(),
                player.getX(),
                tolerance
        );
    }
//US-13: frammenti di stelle con frequenza variabile

    private StarFragmentSpawner newFixedSpawner(double interval) {
        return new StarFragmentSpawner(
                new StarFragmentCreator(-60.0, 140.0, 400.0),
                () -> interval,
                new Random(7),
                18.0,   // dimensione frammento
                40.0,   // quota di comparsa
                400.0   // raggio orizzontale attorno al giocatore
        );
    }

    @Test
    void shouldHaveNoStarFragmentSpawnerByDefault() {
        assertNull(model.getStarFragmentSpawner());
        model.update(5.0);
        assertTrue(model.getObstacles().isEmpty());
    }

    @Test
    void shouldSpawnStarFragmentsDuringPlay() {
        StarFragmentSpawner spawner = newFixedSpawner(1.0);
        model.setStarFragmentSpawner(spawner);

        assertSame(spawner, model.getStarFragmentSpawner());

        model.update(0.5);
        assertTrue(model.getObstacles().isEmpty());

        model.update(0.5);
        assertEquals(1, model.getObstacles().size());
        assertInstanceOf(StarFragment.class, model.getObstacles().get(0));
    }

    @Test
    void shouldNotSpawnStarFragmentsWhilePaused() {
        model.setStarFragmentSpawner(newFixedSpawner(1.0));

        model.pause();
        model.update(5.0);
        assertTrue(model.getObstacles().isEmpty(), "In pausa non devono comparire frammenti.");

        model.resume();
        model.update(1.0);
        assertEquals(1, model.getObstacles().size());
    }
}
