package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Starbit e fossi: lo starbit atterra solo se il suo centro è sopra il terreno;
 * se cade in un fosso viene rimosso quando esce dal fondo della mappa.
 */
class StarbitPitTest {

    private static final double DELTA = 1e-6;
    private static final double GROUND_TOP = 600.0;
    private static final double MAP_BOTTOM = 720.0;   // 600 + 120

    // terreno [0, 200) - fosso [200, 300) - terreno [300, 1500)
    private TerrainMap terrainMap;

    @BeforeEach
    void setUp() {
        terrainMap = new TerrainMap();
        terrainMap.addComponent(new GroundSegment(0.0, GROUND_TOP, 200.0, 120.0));
        terrainMap.addComponent(new GroundSegment(300.0, GROUND_TOP, 1200.0, 120.0));
    }

    /** Starbit 10x10 che cade dritto (vx = 0) a 100 px/s. */
    private Starbit starbitAt(double x, double y) {
        return new Starbit(x, y, 10.0, 10.0, 0.0, 100.0, MAP_BOTTOM);
    }

    @Test
    void shouldFallIntoPitWhenCenterIsOverPit() {
        // x 196..206: tocca il bordo del terreno (fino a 200) ma il centro (201) è sopra il fosso
        Starbit starbit = starbitAt(196.0, 585.0);

        starbit.update(0.1, terrainMap);   // il fondo passa da 595 a 605: attraversa y = 600

        assertInstanceOf(StarbitFallingState.class, starbit.getState());
        assertEquals(595.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldFallIntoPitFromTheOtherEdgeToo() {
        // x 294..304: tocca il terreno di destra (da 300) ma il centro (299) è sopra il fosso
        Starbit starbit = starbitAt(294.0, 585.0);

        starbit.update(0.1, terrainMap);

        assertInstanceOf(StarbitFallingState.class, starbit.getState());
        assertEquals(595.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldLandOnEdgeWhenCenterIsOverGround() {
        // test di protezione: x 192..202, il centro (197) è ancora sopra il terreno
        Starbit starbit = starbitAt(192.0, 585.0);

        starbit.update(0.1, terrainMap);

        assertInstanceOf(StarbitGroundedState.class, starbit.getState());
        assertEquals(GROUND_TOP - 10.0, starbit.getY(), DELTA);
    }

    @Test
    void shouldBeRemovedOnlyAfterFallingBelowTheBottomOfTheMap() {
        Starbit starbit = starbitAt(245.0, 650.0);   // in mezzo al fosso

        starbit.update(0.6, terrainMap);             // y = 710: ancora visibile nel fosso
        assertFalse(starbit.isRemoved());

        starbit.update(0.1, terrainMap);             // y = 720: è uscito dal fondo della mappa
        assertTrue(starbit.isRemoved());
    }

    @Test
    void shouldRemoveStarbitThatFellIntoPitFromLevel() {
        Player player = new Player(1000.0, GROUND_TOP - 32.0, 32.0, 32.0);
        LevelModel model = new LevelModel(player, terrainMap, 200.0, 300.0, 800.0);
        Starbit starbit = starbitAt(245.0, 500.0);
        model.addObstacle(starbit);

        for (int i = 0; i < 150; i++) {              // 2,4 s: lo starbit arriva a y = 740
            model.update(0.016);
        }

        assertFalse(model.getObstacles().contains(starbit));
    }
}
