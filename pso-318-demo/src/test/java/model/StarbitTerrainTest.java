package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StarbitTerrainTest {

    private static final double DELTA = 1e-6;

    @Test
    void shouldLandOnGroundSegment() {
        // Verifies that a falling starbit stops when it reaches a ground segment.
        TerrainMap terrainMap = new TerrainMap();

        terrainMap.addComponent(
                new GroundSegment(0.0, 600.0, 200.0, 120.0)
        );

        Starbit starbit = new Starbit(
                50.0, 550.0, 10.0, 10.0,
                0.0, 100.0, 720.0
        );

        starbit.update(0.5, terrainMap);

        assertEquals(590.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldLandOnFloatingPlatform() {
        // Verifies that a falling starbit stops when it reaches a floating platform.
        TerrainMap terrainMap = new TerrainMap();

        terrainMap.addComponent(
                new FloatingPlatform(0.0, 450.0, 200.0, 20.0)
        );

        Starbit starbit = new Starbit(
                50.0, 400.0, 10.0, 10.0,
                0.0, 100.0, 720.0
        );

        starbit.update(0.5, terrainMap);

        assertEquals(440.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldContinueFallingWhenThereIsNoSurfaceBelow() {
        // Verifies that a starbit keeps falling when no terrain surface is below it.
        TerrainMap terrainMap = new TerrainMap();

        Starbit starbit = new Starbit(
                300.0, 550.0, 10.0, 10.0,
                0.0, 100.0, 720.0
        );

        starbit.update(0.5, terrainMap);

        assertEquals(600.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldStopAtSideWallOfFloatingPlatformWhenFallingDiagonally() {
        TerrainMap terrainMap = new TerrainMap();
        terrainMap.addComponent(new FloatingPlatform(200.0, 300.0, 100.0, 40.0));

        // Starbit 10x10 accanto alla piattaforma, si muove a destra (vx=200) e scende piano (vy=10)
        Starbit starbit = new Starbit(
                180.0, 305.0, 10.0, 10.0,
                200.0, 10.0, 720.0
        );

        starbit.update(0.5, terrainMap); // Senza collisione andrebbe a x = 280

        assertEquals(190.0, starbit.getX(), DELTA); // 200 - 10 = 190
        assertFalse(starbit.isRemoved());
    }

}

