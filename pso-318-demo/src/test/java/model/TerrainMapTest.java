

package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerrainMapTest {

    @Test
    void shouldBeEmptyWhenCreated() {
        // Verifies that a newly created terrain map contains no surfaces.
        TerrainMap terrainMap = new TerrainMap();

        assertTrue(terrainMap.getSurfaces().isEmpty());
    }

    @Test
    void shouldContainAddedGroundSegment() {
        // Verifies that a ground segment is stored in the terrain map.
        TerrainMap terrainMap = new TerrainMap();

        GroundSegment ground =
                new GroundSegment(0.0, 600.0, 500.0, 120.0);

        terrainMap.addComponent(ground);

        assertTrue(terrainMap.getSurfaces().contains(ground));
    }

    @Test
    void shouldContainAddedFloatingPlatform() {
        // Verifies that a floating platform is stored in the terrain map.
        TerrainMap terrainMap = new TerrainMap();

        FloatingPlatform platform =
                new FloatingPlatform(300.0, 450.0, 150.0, 20.0);

        terrainMap.addComponent(platform);

        assertTrue(terrainMap.getSurfaces().contains(platform));
    }

    @Test
    void shouldContainAllAddedSurfaces() {
        // Verifies that the map stores multiple ground segments and platforms.
        TerrainMap terrainMap = new TerrainMap();

        GroundSegment ground1 =
                new GroundSegment(0.0, 600.0, 500.0, 120.0);

        GroundSegment ground2 =
                new GroundSegment(700.0, 600.0, 400.0, 120.0);

        FloatingPlatform platform =
                new FloatingPlatform(300.0, 450.0, 150.0, 20.0);

        terrainMap.addComponent(ground1);
        terrainMap.addComponent(ground2);
        terrainMap.addComponent(platform);

        assertEquals(3, terrainMap.getSurfaces().size());
        assertTrue(terrainMap.getSurfaces().contains(ground1));
        assertTrue(terrainMap.getSurfaces().contains(ground2));
        assertTrue(terrainMap.getSurfaces().contains(platform));
    }

    @Test
    void shouldReturnBottomOfLowestSurface() {
        // Verifies that the bottom of the map is the lowest edge among all surfaces.
        TerrainMap terrainMap = new TerrainMap();
        terrainMap.addComponent(new FloatingPlatform(300.0, 450.0, 150.0, 20.0));
        terrainMap.addComponent(new GroundSegment(0.0, 600.0, 500.0, 120.0));

        assertEquals(720.0, terrainMap.getBottomY(), 1e-6);
    }

    @Test
    void shouldHaveNoBottomWhenEmpty() {
        // Verifies that an empty map never removes falling starbits.
        assertEquals(Double.POSITIVE_INFINITY, new TerrainMap().getBottomY());
    }

    @Test
    void shouldStopHorizontalMovementAtLeftWallOfSurface() {
        TerrainMap terrainMap = new TerrainMap();
        terrainMap.addComponent(new GroundSegment(200.0, 500.0, 200.0, 200.0));

        // Entità 40x50 a y=520 (sovrapposta verticalmente al segmento 500..700)
        // Si sposta da x=150 a x=250 verso destra -> deve fermarsi a 200 - 40 = 160
        double resolvedX = terrainMap.resolveHorizontalCollision(
                150.0, 250.0, 520.0, 40.0, 50.0
        );

        assertEquals(160.0, resolvedX, 1e-6);
    }

    @Test
    void shouldStopHorizontalMovementAtRightWallOfSurface() {
        TerrainMap terrainMap = new TerrainMap();
        terrainMap.addComponent(new GroundSegment(0.0, 500.0, 100.0, 200.0));

        // Si sposta da x=110 a x=10 verso sinistra -> deve fermarsi a 100
        double resolvedX = terrainMap.resolveHorizontalCollision(
                110.0, 10.0, 520.0, 40.0, 50.0
        );

        assertEquals(100.0, resolvedX, 1e-6);
    }

    @Test
    void shouldNotBlockHorizontalMovementWhenStandingOnTopOfSurface() {
        TerrainMap terrainMap = new TerrainMap();
        terrainMap.addComponent(new GroundSegment(0.0, 500.0, 500.0, 100.0));

        // y + height = 450 + 50 = 500 (appoggiato esattamente sopra, nessuna sovrapposizione stretta)
        double resolvedX = terrainMap.resolveHorizontalCollision(
                100.0, 150.0, 450.0, 40.0, 50.0
        );

        assertEquals(150.0, resolvedX, 1e-6);
    }

}
