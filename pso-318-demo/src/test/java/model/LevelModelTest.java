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
        assertInstanceOf(AirborneState.class, player.getVerticalState());

        for (int i = 0; i < 20; i++) {
            model.update(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(400.0 - player.getHeight(), player.getY(), tolerance);
    }


    @Test
    void shouldJumpAndLandBackOnGroundWithoutSinking() {
        model.jumpPlayer();
        assertInstanceOf(AirborneState.class, player.getVerticalState());

        // Simula diversi tick fino alla ricaduta oltre groundY
        for (int i = 0; i < 20; i++) {
            model.update(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getVerticalState());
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
    @Test
    void shouldCollectExtraLifeIncreasePlayerLivesAndRemoveItFromLevel() {
        CollectibleCreator lifeCreator = new ExtraLifeCreator();
        lifeCreator.spawnCollectible(model, 180.0, 368.0, 24.0, 24.0);

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(6, player.getLives());
        assertTrue(model.getCollectibles().isEmpty());
    }

    @Test
    void shouldNotExceedNinetyNineLivesWhenCollectingExtraLifeInLevel() {
        Player maxLivesPlayer = new Player(100.0, 368.0, 32.0, 32.0, 99, 4, 0);
        LevelModel customModel = new LevelModel(maxLivesPlayer, 400.0, 200.0, 300.0, 800.0);
        CollectibleCreator lifeCreator = new ExtraLifeCreator();
        lifeCreator.spawnCollectible(customModel, 180.0, 368.0, 24.0, 24.0);

        customModel.setMovingRight(true);
        customModel.update(0.5);

        assertEquals(99, maxLivesPlayer.getLives());
        assertTrue(customModel.getCollectibles().isEmpty());
    }
//US-13: frammenti di stelle con frequenza variabile

    private StarbitSpawner newFixedSpawner(double interval) {
        return new StarbitSpawner(
                new StarbitCreator(-60.0, 140.0, 400.0),
                () -> interval,
                new Random(7),
                18.0,   // dimensione frammento
                40.0,   // quota di comparsa
                400.0   // raggio orizzontale attorno al giocatore
        );
    }

    @Test
    void shouldHaveNoStarbitSpawnerByDefault() {
        assertNull(model.getStarbitSpawner());
        model.update(5.0);
        assertTrue(model.getObstacles().isEmpty());
    }

    @Test
    void shouldSpawnStarbitsDuringPlay() {
        StarbitSpawner spawner = newFixedSpawner(1.0);
        model.setStarbitSpawner(spawner);

        assertSame(spawner, model.getStarbitSpawner());

        model.update(0.5);
        assertTrue(model.getObstacles().isEmpty());

        model.update(0.5);
        assertEquals(1, model.getObstacles().size());
        assertInstanceOf(Starbit.class, model.getObstacles().get(0));
    }

    @Test
    void shouldNotSpawnStarbitsWhilePaused() {
        model.setStarbitSpawner(newFixedSpawner(1.0));

        model.pause();
        model.update(5.0);
        assertTrue(model.getObstacles().isEmpty(), "In pausa non devono comparire frammenti.");

        model.resume();
        model.update(1.0);
        assertEquals(1, model.getObstacles().size());
    }

    @Test
    void fallingBelowWindowZerosHealth() {
        player.setY(740);

        model.update(0.016);

        assertEquals(0, player.getHealth());
    }
    @Test
    void levelModel_storesInitialPlayerCoordinates() {
        assertEquals(100.0, model.getStartX(), tolerance);
        assertEquals(368.0, model.getStartY(), tolerance);
    }

    @Test
    void losingAllHealthDuringUpdate_triggersOopsStateAndDecrementsLivesOnce() {
        int initialLives = player.getLives();

        player.takeDamage(4);
        assertEquals(0, player.getHealth());
        assertEquals(initialLives, player.getLives());

        model.update(0.016);

        assertTrue(model.isOops());
        assertInstanceOf(OopsState.class, model.getGameState());
        assertEquals(initialLives - 1, player.getLives());
        assertFalse(model.isRestartRequested());
    }

    @Test
    void pitFall_triggersOopsAndDecrementsLivesExactlyOnce() {
        int initialLives = player.getLives();

        player.setY(800.0);
        model.update(0.016);

        assertEquals(0, player.getHealth());
        assertTrue(model.isOops());
        assertEquals(initialLives - 1, player.getLives());
    }

    @Test
    void duringOopsState_playerMovementAndPhysicsAreFrozen() {
        model.setMovingRight(true);
        player.setX(300.0);
        player.setY(318.0);
        player.takeDamage(4);

        model.update(0.016);
        assertTrue(model.isOops());

        double frozenX = player.getX();
        double frozenY = player.getY();
        int livesAfterOops = player.getLives();

        model.update(0.1);

        assertTrue(model.isOops());
        assertEquals(frozenX, player.getX(), tolerance);
        assertEquals(frozenY, player.getY(), tolerance);
        assertEquals(livesAfterOops, player.getLives());
        assertFalse(model.isRestartRequested());
    }

    @Test
    void afterOopsDurationExpires_requestsRestartAndRespawnsPlayerAtStart() {
        int initialLives = player.getLives();

        player.setX(450.0);
        player.setY(250.0);
        player.setVx(200.0);
        player.setVy(-100.0);
        player.addStarbits(10);
        player.setVerticalState(new AirborneState());
        player.setDamageState(new InvulnerableState(3.0));
        player.takeFatalDamage();

        model.update(0.016);
        assertTrue(model.isOops());

        model.update(LevelModel.DEFAULT_OOPS_DURATION + 0.01);

        assertTrue(model.isRestartRequested());
        assertEquals(initialLives - 1, player.getLives());
        assertEquals(100.0, player.getX(), tolerance);
        assertEquals(368.0, player.getY(), tolerance);
        assertEquals(0.0, player.getVx(), tolerance);
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(4, player.getHealth());
        assertEquals(0, player.getStarbits());
        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertFalse(player.isInvulnerable());
        assertFalse(model.isOops());
        assertInstanceOf(PlayingState.class, model.getGameState());
    }

    @Test
    void losingLastLife_triggersGameOverDirectlySkippingOops() {
        while (player.getLives() > 1) {
            player.loseLife();
        };

        player.takeDamage(4);
        model.update(0.016);

        assertEquals(0, player.getLives());
        assertTrue(model.isGameOver());
        assertInstanceOf(GameOverState.class, model.getGameState());
        assertFalse(model.isOops());
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void duringGameOverState_playerMovementAndPhysicsAreFrozen() {
        while (player.getLives() > 1) {
            player.loseLife();
        }
        model.setMovingRight(true);
        player.setX(300.0);
        player.setY(318.0);
        player.takeFatalDamage();

        model.update(0.016);
        assertTrue(model.isGameOver());

        double frozenX = player.getX();
        double frozenY = player.getY();

        model.update(1.0);

        assertTrue(model.isGameOver());
        assertEquals(frozenX, player.getX(), tolerance);
        assertEquals(frozenY, player.getY(), tolerance);
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void afterGameOverDurationExpires_requestsMainMenu() {
        while (player.getLives() > 1) {
            player.loseLife();
        }

        player.takeFatalDamage();
        model.update(0.016);
        assertTrue(model.isGameOver());

        model.update(LevelModel.DEFAULT_GAME_OVER_DURATION + 0.01);

        assertTrue(model.isMainMenuRequested());
        assertTrue(model.consumeMainMenuRequest());
        assertFalse(model.isMainMenuRequested());
    }
    @Test
    void shouldRecordCollectedExtraLifeIdWhenCollected() {
        java.util.Set<String> collectedIds = new java.util.HashSet<>();
        model.setCollectedExtraLifeIds(collectedIds);

        CollectibleCreator lifeCreator = new ExtraLifeCreator();
        lifeCreator.spawnCollectible(model, 100.0, 368.0, 24.0, 24.0);

        model.resolveCollectibleCollisions();

        assertTrue(collectedIds.contains("extra_life_1"));
        assertEquals(6, player.getLives());
        assertTrue(model.getCollectibles().isEmpty());
    }

    @Test
    void shouldSkipSpawningExtraLifeIfIdWasAlreadyCollected() {
        java.util.Set<String> collectedIds = new java.util.HashSet<>();
        collectedIds.add("extra_life_1");
        model.setCollectedExtraLifeIds(collectedIds);

        CollectibleCreator lifeCreator = new ExtraLifeCreator();
        lifeCreator.spawnCollectible(model, 100.0, 368.0, 24.0, 24.0);
        lifeCreator.spawnCollectible(model, 200.0, 368.0, 24.0, 24.0);

        assertEquals(1, model.getCollectibles().size());
        ExtraLife remaining = (ExtraLife) model.getCollectibles().get(0);
        assertEquals("extra_life_2", remaining.getId());
    }

}
