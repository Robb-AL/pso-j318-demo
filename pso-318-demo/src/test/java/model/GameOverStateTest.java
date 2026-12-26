package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameOverStateTest {

    @Test
    void isPaused_returnsFalse() {
        GameOverState state = new GameOverState(3.0);
        assertFalse(state.isPaused());
    }

    @Test
    void update_decrementsRemainingTimeWithoutFinishingBeforeExpiry() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 0, 0, 0);
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        GameOverState state = new GameOverState(3.0);
        model.setGameState(state);

        state.update(model, 1.0);

        assertEquals(2.0, state.getRemainingTime(), 1e-6);
        assertTrue(model.isGameOver());
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void update_callsFinishGameOverWhenTimerExpires() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 0, 0, 0);
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        GameOverState state = new GameOverState(3.0);
        model.setGameState(state);

        state.update(model, 3.0);

        assertEquals(0.0, state.getRemainingTime(), 1e-6);
        assertTrue(model.isMainMenuRequested());
    }
}
