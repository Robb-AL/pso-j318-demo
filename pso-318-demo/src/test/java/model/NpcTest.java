package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class NpcTest {

    private static final double TOLERANCE = 1e-6;

    private Player player;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        player = new Player(120.0, 568.0, 32.0, 32.0);
        model = new LevelModel(player, 600.0, 250.0, 500.0, 500.0);
    }

    @Test
    void shouldInitializeNpcWithPositionSizeAndComponentCost() {
        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 20);

        assertEquals(220.0, npc.getX(), TOLERANCE);
        assertEquals(552.0, npc.getY(), TOLERANCE);
        assertEquals(32.0, npc.getWidth(), TOLERANCE);
        assertEquals(48.0, npc.getHeight(), TOLERANCE);
        assertEquals(20, npc.getComponentCost());
    }

    @Test
    void shouldReturnDialogueLineContainingComponentCost() {
        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 20);

        String dialogue = npc.getDialogue();

        assertNotNull(dialogue);
        assertFalse(dialogue.isBlank());
        assertTrue(dialogue.contains("20"),
                "La linea di dialogo deve dichiarare esplicitamente il costo del componente (20).");
    }

    @Test
    void shouldUpdateDialogueWhenComponentCostChanges() {
        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 20);
        npc.setComponentCost(35);

        assertEquals(35, npc.getComponentCost());
        assertTrue(npc.getDialogue().contains("35"));
    }

    @Test
    void shouldRejectNegativeComponentCost() {
        assertThrows(IllegalArgumentException.class,
                () -> new Npc(220.0, 552.0, 32.0, 48.0, -5));

        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 20);
        assertThrows(IllegalArgumentException.class, () -> npc.setComponentCost(-1));
    }

    @Test
    void shouldStoreNpcInLevelModelAndSyncRequiredStarbits() {
        AtomicInteger notifications = new AtomicInteger(0);
        model.addListener(updated -> notifications.incrementAndGet());

        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 25);
        model.setNpc(npc);

        assertSame(npc, model.getNpc());
        assertEquals(25, model.getRequiredStarbits());
        assertTrue(notifications.get() >= 1);
    }

    @Test
    void shouldKeepNpcCostSynchronizedWhenRequiredStarbitsChangesOnModel() {
        Npc npc = new Npc(220.0, 552.0, 32.0, 48.0, 20);
        model.setNpc(npc);

        model.setRequiredStarbits(30);

        assertEquals(30, npc.getComponentCost());
        assertTrue(npc.getDialogue().contains("30"));
    }
}

