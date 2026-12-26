package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OopsStateTest {

    @Test
    void isPaused_returnsFalse() {
        OopsState state = new OopsState(1.5);
        assertFalse(state.isPaused());
    }

    @Test
    void update_decrementsRemainingTimeWithoutFinishingBeforeExpiry() {
        Player player = new Player(120.0, 568.0, 32.0, 32.0, 5, 0, 10);
        LevelModel model = new LevelModel(player, 600.0, 250.0, 500.0, 500.0);
        OopsState state = new OopsState(1.5);
        model.setGameState(state);

        state.update(model, 0.5);

        assertEquals(1.0, state.getRemainingTime(), 1e-6);
        assertTrue(model.isOops());
        assertFalse(model.isRestartRequested());
    }

    @Test
    void update_callsFinishOopsWhenTimerExpires() {
        Player player = new Player(120.0, 568.0, 32.0, 32.0, 5, 0, 10);
        LevelModel model = new LevelModel(player, 600.0, 250.0, 500.0, 500.0);
        OopsState state = new OopsState(1.5);
        model.setGameState(state);

        state.update(model, 1.5);

        assertEquals(0.0, state.getRemainingTime(), 1e-6);
        assertFalse(model.isOops());
        assertTrue(model.isRestartRequested());
    }
}
