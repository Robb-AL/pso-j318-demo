package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarnivorousPlantTest {

    private Player player;
    private CarnivorousPlant plant;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        plant = new CarnivorousPlant(110.0, 368.0, 32.0, 32.0);
    }

    @Test
    void shouldDetectCollisionWhenBoundingBoxesOverlap() {
        assertTrue(plant.intersects(player));
    }

    @Test
    void shouldNotDetectCollisionWhenPlayerIsFarAway() {
        Player farPlayer = new Player(200.0, 368.0, 32.0, 32.0);
        assertFalse(plant.intersects(farPlayer));
    }

    @Test
    void shouldNotDetectCollisionWhenOnlyTouchingEdges() {
        CarnivorousPlant adjacentPlant = new CarnivorousPlant(132.0, 368.0, 32.0, 32.0);
        assertFalse(adjacentPlant.intersects(player));
    }

    @Test
    void shouldInflictOnePointOfDamageOnContact() {
        int initialHealth = player.getHealth(); // 4

        plant.onPlayerContact(player);

        assertEquals(initialHealth - 1, player.getHealth());
    }
}