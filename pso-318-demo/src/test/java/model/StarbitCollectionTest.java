package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * US-16: raccolta dei frammenti di stelle.
 * Uno starbit a terra (StarbitGroundedState) toccato dal player viene rimosso
 * dalla mappa e il contatore dei frammenti del player aumenta di uno.
 */
class StarbitCollectionTest {

    private static final double GROUND_Y = 400.0;
    private static final double FRAME = 1.0 / 60.0;

    private Player player;
    private Starbit groundedStarbit;

    @BeforeEach
    void setUp() {
        // player 32x32 appoggiato a terra: base a y = 400
        player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        // starbit 16x16 già a terra sotto i piedi del player (base a y = 400)
        groundedStarbit = new Starbit(110.0, 384.0, 16.0, 16.0, 0.0, 150.0, GROUND_Y);
        groundedStarbit.setState(new StarbitGroundedState());
    }

    // --- Player: contatore dei frammenti ---

    @Test
    void shouldIncreaseStarbitCounterByAmount() {
        player.addStarbits(1);

        assertEquals(1, player.getStarbits());
    }

    @Test
    void shouldIgnoreNonPositiveStarbitAddition() {
        player.addStarbits(0);
        player.addStarbits(-3);

        assertEquals(0, player.getStarbits());
    }

    // --- StarbitGroundedState: raccolta al contatto ---

    @Test
    void shouldIncreaseCounterByOneWhenPlayerTouchesGroundedStarbit() {
        groundedStarbit.onPlayerContact(player);

        assertEquals(1, player.getStarbits());
    }

    @Test
    void shouldRemoveGroundedStarbitWhenCollected() {
        groundedStarbit.onPlayerContact(player);

        assertTrue(groundedStarbit.isRemoved());
    }

    @Test
    void shouldCountStarbitOnlyOnceEvenWithRepeatedContact() {
        groundedStarbit.onPlayerContact(player);
        groundedStarbit.onPlayerContact(player);

        assertEquals(1, player.getStarbits());
    }

    @Test
    void shouldNotDamagePlayerWhenCollecting() {
        int initialHealth = player.getHealth();

        groundedStarbit.onPlayerContact(player);

        assertEquals(initialHealth, player.getHealth());
    }

    @Test
    void shouldNotCountFallingStarbitOnContact() {
        Starbit fallingStarbit = new Starbit(110.0, 100.0, 16.0, 16.0, 0.0, 150.0, GROUND_Y);

        fallingStarbit.onPlayerContact(player);

        assertEquals(0, player.getStarbits());
    }

    // --- LevelModel: il frammento sparisce dalla mappa e il contatore sale ---

    @Test
    void shouldRemoveCollectedStarbitFromLevel() {
        LevelModel model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        model.addObstacle(groundedStarbit);

        model.update(FRAME);

        assertFalse(model.getObstacles().contains(groundedStarbit));
        assertEquals(1, player.getStarbits());
    }

    @Test
    void shouldKeepGroundedStarbitInLevelWhenPlayerDoesNotTouchIt() {
        LevelModel model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        Starbit farStarbit = new Starbit(600.0, 384.0, 16.0, 16.0, 0.0, 150.0, GROUND_Y);
        farStarbit.setState(new StarbitGroundedState());
        model.addObstacle(farStarbit);

        model.update(FRAME);

        assertTrue(model.getObstacles().contains(farStarbit));
        assertEquals(0, player.getStarbits());
    }

    @Test
    void shouldCountEachCollectedStarbit() {
        LevelModel model = new LevelModel(player, GROUND_Y, 200.0, 300.0, 800.0);
        Starbit secondStarbit = new Starbit(120.0, 384.0, 16.0, 16.0, 0.0, 150.0, GROUND_Y);
        secondStarbit.setState(new StarbitGroundedState());
        model.addObstacle(groundedStarbit);
        model.addObstacle(secondStarbit);

        model.update(FRAME);

        assertEquals(2, player.getStarbits());
        assertTrue(model.getObstacles().isEmpty());
    }
}
