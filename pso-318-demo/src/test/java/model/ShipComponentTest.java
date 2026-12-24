package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipComponentTest {

    private static final double TOLERANCE = 1e-6;
    private static final double GROUND_Y = 600.0;

    private Player player;
    private LevelModel model;
    private Npc npc;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, GROUND_Y - 32.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, GROUND_Y, 250.0, 500.0, 500.0);
        npc = new Npc(210.0, GROUND_Y - 48.0, 32.0, 48.0, 20);
        model.setNpc(npc);
    }

    @Test
    void shouldSpawnComponentNextToNpcWhenPlayerHasEnoughStarbitsAndIsNear() {
        player.addStarbits(20);
        // Avvicina il player all'NPC (entro il raggio di interazione)
        player.setX(185.0);

        model.update(0.016);

        assertTrue(npc.isComponentSpawned(),
                "Il componente deve risultare generato quando il player ha >= 20 frammenti ed è vicino all'NPC.");
        assertTrue(model.getCollectibles().stream().anyMatch(c -> c instanceof ShipComponent),
                "Un ShipComponent deve comparire tra i collezionabili del livello.");

        Collectible spawned = model.getCollectibles().stream()
                .filter(c -> c instanceof ShipComponent)
                .findFirst()
                .orElseThrow();
        assertTrue(spawned.getX() > npc.getX(),
                "Il componente deve comparire accanto all'NPC.");
    }

    @Test
    void shouldNotSpawnComponentWhenStarbitsAreBelowRequiredThreshold() {
        player.addStarbits(19);
        player.setX(185.0);

        model.update(0.016);

        assertFalse(npc.isComponentSpawned());
        assertTrue(model.getCollectibles().stream().noneMatch(c -> c instanceof ShipComponent));
    }

    @Test
    void shouldNotSpawnComponentWhenPlayerIsFarFromNpc() {
        player.addStarbits(25);
        player.setX(20.0);

        model.update(0.016);

        assertFalse(npc.isComponentSpawned());
        assertTrue(model.getCollectibles().stream().noneMatch(c -> c instanceof ShipComponent));
    }

    @Test
    void shouldSpawnComponentOnlyOnce() {
        player.addStarbits(40);
        player.setX(185.0);

        model.update(0.016);
        model.update(0.016);

        long componentCount = model.getCollectibles().stream()
                .filter(c -> c instanceof ShipComponent)
                .count();
        assertEquals(1L, componentCount,
                "Il componente dell'NPC deve comparire una sola volta.");
    }

    @Test
    void shouldDecrementStarbitsAndCompleteLevelWhenComponentIsCollected() {
        player.addStarbits(25);
        CollectibleCreator creator = new ShipComponentCreator(20, model);
        Collectible component = creator.spawnCollectible(model, 105.0, GROUND_Y - 28.0, 28.0, 28.0);

        model.resolveCollectibleCollisions();

        assertTrue(component.isCollected());
        assertEquals(5, player.getStarbits(),
                "Il contatore dei frammenti deve essere decrementato del costo del componente (25 - 20 = 5).");
        assertTrue(model.isLevelCompleted(),
                "La raccolta del componente deve avviare la routine di livello completato.");
        assertInstanceOf(LevelCompletedState.class, model.getGameState());
    }

    @Test
    void shouldFreezeGameplayWhenLevelIsCompleted() {
        player.addStarbits(20);
        CollectibleCreator creator = new ShipComponentCreator(20, model);
        creator.spawnCollectible(model, 105.0, GROUND_Y - 28.0, 28.0, 28.0);

        model.resolveCollectibleCollisions();
        assertTrue(model.isLevelCompleted());

        double completedX = player.getX();
        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(completedX, player.getX(), TOLERANCE,
                "Una volta completato il livello, il flusso di movimento deve fermarsi.");
    }
    @Test
    void shouldRejectNegativeCostOrNullLevelModel() {
        assertThrows(IllegalArgumentException.class,
                () -> new ShipComponent(0, 0, 20, 20, -1, model));
        assertThrows(NullPointerException.class,
                () -> new ShipComponent(0, 0, 20, 20, 10, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ShipComponentCreator(-5, model));
        assertThrows(NullPointerException.class,
                () -> new ShipComponentCreator(10, null));
    }

    @Test
    void shouldUpdateNpcDialogueAfterComponentSpawns() {
        player.addStarbits(20);
        player.setX(185.0);

        model.update(0.016);

        assertTrue(npc.getDialogue().contains("componente"),
                "Dopo la comparsa del componente il dialogo dell'NPC deve invitare a raccoglierlo.");
    }
}

