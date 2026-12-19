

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
}
