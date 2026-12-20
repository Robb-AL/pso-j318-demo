package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelModelTerrainTest {

    private static final double DELTA = 1e-6;

    private Player player;
    private TerrainMap terrainMap;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        // Creates a player and an empty terrain map.
        player = new Player(50.0, 568.0, 32.0, 32.0);

        terrainMap = new TerrainMap();

        model = new LevelModel(player, terrainMap, 100.0, 200.0, 400.0);
    }

    @Test
    void shouldLandOnGroundSegment() {
        // Verifies that the player lands on a ground segment when falling onto it.
        terrainMap.addComponent(
                new GroundSegment(0.0, 500.0, 100.0, 120.0)
        );

        player.setY(400.0);
        player.setVy(200.0);
        player.setVerticalState(new AirborneState());

        model.update(0.5);

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(468.0, player.getY(), DELTA);
    }

    @Test
    void shouldNotFallThroughGroundSegment() {
        // Verifies that the player cannot pass through a ground segment.
        terrainMap.addComponent(
                new GroundSegment(0.0, 500.0, 100.0, 120.0)
        );

        player.setY(400.0);
        player.setVy(200.0);
        player.setVerticalState(new AirborneState());

        model.update(1.0);

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(468.0, player.getY(), DELTA);
    }

    @Test
    void shouldRemainOnGroundWhileMoving() {
        // Verifies that the player remains supported while moving on the ground.
        terrainMap.addComponent(
                new GroundSegment(0.0, 500.0, 200.0, 120.0)
        );

        player.setY(468.0);
        player.setVerticalState(new GroundedState());

        model.setMovingRight(true);
        model.update(0.1);

        assertEquals(60.0, player.getX(), DELTA);
        assertEquals(468.0, player.getY(), DELTA);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
    }

    @Test
    void shouldFallWhenLeavingGroundSegment() {
        // Verifies that the player starts falling after leaving the ground edge.
        model.setMovingRight(true);
        model.update(0.6);

        assertEquals(110.0, player.getX(), DELTA);
        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }

    @Test
    void shouldFallIntoGapBetweenGroundSegments() {
        // Verifies that the player falls when moving into a gap between ground segments.
        terrainMap.addComponent(
                new GroundSegment(200.0, 600.0, 200.0, 120.0)
        );

        model.setMovingRight(true);
        model.update(0.6);

        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }

    @Test
    void shouldJumpFromOneGroundSegmentToAnother() {
        // Verifies that the player can jump across a gap and land on another segment.
        terrainMap.addComponent(
                new GroundSegment(0.0, 500.0, 100.0, 120.0)
        );
        terrainMap.addComponent(
                new GroundSegment(160.0, 500.0, 200.0, 120.0)
        );

        player.setY(468.0);
        player.setVerticalState(new GroundedState());

        player.jump(200.0);
        model.setMovingRight(true);

        for (int i = 0; i < 10; i++) {
            model.update(0.1);
        }

        assertTrue(player.getX() + player.getWidth() > 160.0);
        assertTrue(player.getX() < 360.0);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(468.0, player.getY(), DELTA);
    }


    @Test
    void shouldLandOnFloatingPlatformFromAbove() {
        // Verifies that the player lands on a floating platform when falling onto it.
        terrainMap.addComponent(
                new FloatingPlatform(0.0, 450.0, 200.0, 20.0)
        );

        player.setY(400.0);
        player.setVy(100.0);
        player.setVerticalState(new AirborneState());

        model.update(0.3);

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(418.0, player.getY(), DELTA);
    }

    @Test
    void shouldRemainOnFloatingPlatformWhileMoving() {
        // Verifies that the player remains supported while moving on a floating platform.
        terrainMap.addComponent(
                new FloatingPlatform(0.0, 450.0, 200.0, 20.0)
        );

        player.setY(418.0);
        player.setVerticalState(new GroundedState());

        model.setMovingRight(true);
        model.update(0.1);

        assertEquals(60.0, player.getX(), DELTA);
        assertEquals(418.0, player.getY(), DELTA);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
    }

    @Test
    void shouldFallWhenLeavingFloatingPlatform() {
        // Verifies that the player remains supported on the platform before falling off its edge.
        terrainMap.addComponent(
                new FloatingPlatform(0.0, 450.0, 100.0, 20.0)
        );

        player.setY(418.0);
        player.setVerticalState(new GroundedState());

        model.update(0.1);
        assertInstanceOf(GroundedState.class, player.getVerticalState());

        model.setMovingRight(true);
        model.update(0.6);

        assertEquals(110.0, player.getX(), DELTA);
        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }

    @Test
    void shouldContinueWalkingOnGroundBelowFloatingPlatform() {
        // Verifies that a floating platform does not block the ground below it.
        terrainMap.addComponent(
                new GroundSegment(0.0, 600.0, 200.0, 120.0)
        );
        terrainMap.addComponent(
                new FloatingPlatform(40.0, 450.0, 100.0, 20.0)
        );

        model.setMovingRight(true);
        model.update(0.1);

        assertEquals(60.0, player.getX(), DELTA);
        assertEquals(568.0, player.getY(), DELTA);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
    }
    @Test
    void shouldStopJumpingWhenHittingFloatingPlatformFromBelow() {
        // Verifies that jumping stops when the player hits a floating platform from below.
        terrainMap.addComponent(
                new FloatingPlatform(0.0, 450.0, 200.0, 20.0)
        );

        player.setY(470.0);
        player.setVerticalState(new GroundedState());

        player.jump(200.0);

        model.update(0.1);

        assertEquals(0.0, player.getVy(), DELTA);
        assertEquals(470.0, player.getY(), DELTA);
        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }

    @Test
    void shouldJumpAndLandOnFloatingPlatform() {
        // Verifies that the player can jump from the ground and land on a floating platform.
        terrainMap.addComponent(
                new GroundSegment(0.0, 600.0, 300.0, 120.0)
        );

        terrainMap.addComponent(
                new FloatingPlatform(100.0, 560.0, 150.0, 20.0)
        );

        player.setY(568.0);
        player.setVerticalState(new GroundedState());

        player.jump(200.0);
        model.setMovingRight(true);

        for (int i = 0; i < 10; i++) {
            model.update(0.1);
        }

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(528.0, player.getY(), DELTA);
    }

    @Test
    void shouldStopAtLeftWallOfGroundSegmentWhenFallingInPit() {
        terrainMap.addComponent(new GroundSegment(0.0, 500.0, 100.0, 200.0));
        terrainMap.addComponent(new GroundSegment(200.0, 500.0, 200.0, 200.0));

        // Player dentro il fosso (y=520..552), si muove a destra verso la parete a x=200
        player.setX(150.0);
        player.setY(520.0);
        player.setVerticalState(new AirborneState());

        model.setMovingRight(true);
        model.update(0.5); // Senza collisione andrebbe a x = 150 + 50 = 200

        // Deve fermarsi esattamente a 200 - 32 = 168
        assertEquals(168.0, player.getX(), DELTA);
    }

    @Test
    void shouldStopAtRightWallOfGroundSegmentWhenFallingInPit() {
        terrainMap.addComponent(new GroundSegment(0.0, 500.0, 100.0, 200.0));
        terrainMap.addComponent(new GroundSegment(200.0, 500.0, 200.0, 200.0));

        // Player dentro il fosso, si muove a sinistra verso la parete a x=100
        player.setX(110.0);
        player.setY(520.0);
        player.setVerticalState(new AirborneState());

        model.setMovingLeft(true);
        model.update(0.5); // Senza collisione andrebbe a x = 110 - 50 = 60

        assertEquals(100.0, player.getX(), DELTA);
    }

    @Test
    void shouldStopAtSideWallOfFloatingPlatformMidAir() {
        terrainMap.addComponent(new FloatingPlatform(200.0, 400.0, 120.0, 30.0));

        // Player a mezz'aria alla stessa quota verticale della piattaforma (y=390..422)
        player.setX(150.0);
        player.setY(390.0);
        player.setVerticalState(new AirborneState());

        model.setMovingRight(true);
        model.update(0.5); // Senza collisione andrebbe a x = 200

        assertEquals(168.0, player.getX(), DELTA); // 200 - 32 = 168
    }

}

