package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StarbitStateTest {

    private static final double TOLERANCE = 0.0001;
    private static final double GROUND_Y = 400.0;
    // starbit 16x16 a y = 100 con vy = 150: tocca terra dopo (400 - 16 - 100) / 150 ≈ 1,89 s
    private static final double TIME_TO_LAND = 2.0;
    private static final double GROUNDED_LIFETIME = 10.0;

    private Player player;
    private Starbit starbit;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        starbit = new Starbit(100.0, 100.0, 16.0, 16.0, 20.0, 150.0, GROUND_Y);
    }

    // --- Context: stato iniziale e delega ---

    @Test
    void shouldStartInFallingState() {
        assertInstanceOf(StarbitFallingState.class, starbit.getState());
    }

    @Test
    void shouldDelegateUpdateAndContactToCurrentState() {
        SpyState spy = new SpyState();
        starbit.setState(spy);

        starbit.update(0.5);
        starbit.onPlayerContact(player);

        assertEquals(1, spy.updateCalls);
        assertEquals(1, spy.contactCalls);
        assertTrue(starbit.isCollectible());
    }

    // --- In caduta ---

    @Test
    void shouldStayInFallingStateBeforeReachingGround() {
        starbit.update(1.0);

        assertInstanceOf(StarbitFallingState.class, starbit.getState());
    }

    @Test
    void shouldNotBeCollectibleWhileFalling() {
        starbit.update(1.0);

        assertInstanceOf(StarbitFallingState.class, starbit.getState());
        assertFalse(starbit.isCollectible());
    }

    // --- Transizione: in caduta -> a terra ---

    @Test
    void shouldSwitchToGroundedStateWhenReachingGround() {
        starbit.update(TIME_TO_LAND);

        assertInstanceOf(StarbitGroundedState.class, starbit.getState());
        assertEquals(GROUND_Y - starbit.getHeight(), starbit.getY(), TOLERANCE);
    }

    // --- A terra ---

    @Test
    void shouldBeCollectibleWhenGrounded() {
        starbit.update(TIME_TO_LAND);

        assertTrue(starbit.isCollectible());
    }

    @Test
    void shouldNotDamagePlayerWhenGrounded() {
        starbit.update(TIME_TO_LAND);
        int initialHealth = player.getHealth();

        starbit.onPlayerContact(player);

        assertEquals(initialHealth, player.getHealth());
    }

    @Test
    void shouldBeRemovedOnPlayerContactWhenGrounded() {
        // US-16: a terra il contatto lo raccoglie, quindi viene rimosso
        starbit.update(TIME_TO_LAND);

        starbit.onPlayerContact(player);

        assertTrue(starbit.isRemoved());
    }

    @Test
    void shouldNotMoveWhenGrounded() {
        starbit.update(TIME_TO_LAND);
        assertInstanceOf(StarbitGroundedState.class, starbit.getState());
        double landedX = starbit.getX();
        double landedY = starbit.getY();

        starbit.update(0.5);

        assertEquals(landedX, starbit.getX(), TOLERANCE);
        assertEquals(landedY, starbit.getY(), TOLERANCE);
    }

    @Test
    void shouldAccumulateElapsedTimeWhileGrounded() {
        starbit.update(TIME_TO_LAND);

        starbit.update(1.5);

        StarbitGroundedState grounded = assertInstanceOf(StarbitGroundedState.class, starbit.getState());
        assertEquals(1.5, grounded.getElapsed(), TOLERANCE);
    }

    @Test
    void shouldStayOnGroundBeforeLifetimeExpires() {
        starbit.update(TIME_TO_LAND);

        starbit.update(GROUNDED_LIFETIME - 0.1);

        assertFalse(starbit.isRemoved());
        assertInstanceOf(StarbitGroundedState.class, starbit.getState());
        assertTrue(starbit.isCollectible());
    }

    @Test
    void shouldDisappearWhenLifetimeOnGroundExpires() {
        starbit.update(TIME_TO_LAND);

        starbit.update(GROUNDED_LIFETIME);

        assertTrue(starbit.isRemoved());
    }

    // --- Integrazione con LevelModel ---

    @Test
    void shouldNotDamagePlayerTouchingGroundedStarbitInLevelModel() {
        LevelModel model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        Starbit landed = new Starbit(100.0, 340.0, 16.0, 16.0, 0.0, 100.0, GROUND_Y);
        landed.update(1.0); // atterra sotto il player
        model.addObstacle(landed);

        model.update(0.1);

        assertEquals(4, player.getHealth());
        // US-16: toccato a terra viene raccolto e tolto dal livello
        assertFalse(model.getObstacles().contains(landed));
    }

    @Test
    void shouldRemoveGroundedStarbitFromLevelModelAfterLifetime() {
        LevelModel model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        Starbit landed = new Starbit(600.0, 340.0, 16.0, 16.0, 0.0, 100.0, GROUND_Y);
        landed.update(1.0); // atterra lontano dal player
        model.addObstacle(landed);

        model.update(GROUNDED_LIFETIME);

        assertTrue(model.getObstacles().isEmpty());
    }

    /** Stato finto per verificare che Starbit deleghi allo stato corrente. */
    private static class SpyState implements StarbitState {
        int updateCalls = 0;
        int contactCalls = 0;

        @Override
        public void update(Starbit starbit, double deltaTime) {
            updateCalls++;
        }

        @Override
        public void onPlayerContact(Starbit starbit, Player player) {
            contactCalls++;
        }

        @Override
        public boolean isCollectible() {
            return true;
        }
    }
}
