package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** US-25: timer della schermata di congratulazioni e passaggio al prompt di salvataggio. */
class LevelCompletedStateTest {

    private static final double TOLERANCE = 1e-6;

    private Player player;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    @Test
    void shouldNotBePaused() {
        assertFalse(new LevelCompletedState(3.0).isPaused());
        assertFalse(new SavePromptState().isPaused());
    }

    @Test
    void shouldDecrementRemainingTimeWithoutShowingPromptBeforeExpiry() {
        LevelCompletedState state = new LevelCompletedState(3.0);
        model.setGameState(state);

        model.update(1.0);

        assertEquals(2.0, state.getRemainingTime(), TOLERANCE);
        assertTrue(model.isLevelCompleted());
        assertFalse(model.isSavePrompt());
    }

    @Test
    void shouldIgnoreNonPositiveDeltaTime() {
        LevelCompletedState state = new LevelCompletedState(3.0);
        model.setGameState(state);

        model.update(0.0);
        model.update(-1.0);

        assertEquals(3.0, state.getRemainingTime(), TOLERANCE);
    }

    @Test
    void shouldShowSavePromptWhenTimerExpires() {
        model.completeLevel();

        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);

        assertFalse(model.isLevelCompleted());
        assertTrue(model.isSavePrompt());
        assertInstanceOf(SavePromptState.class, model.getGameState());
    }

    @Test
    void shouldKeepSavePromptOpenUntilPlayerAnswers() {
        openSavePrompt();

        model.update(60.0);

        assertTrue(model.isSavePrompt());
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void shouldRequestSaveAndMainMenuWhenPlayerChoosesToSave() {
        openSavePrompt();

        model.answerSavePrompt(true);

        assertTrue(model.isSaveRequested());
        assertTrue(model.isMainMenuRequested());
    }

    @Test
    void shouldRequestOnlyMainMenuWhenPlayerChoosesNotToSave() {
        openSavePrompt();

        model.answerSavePrompt(false);

        assertFalse(model.isSaveRequested());
        assertTrue(model.isMainMenuRequested());
    }

    @Test
    void shouldIgnoreAnswerWhenSavePromptIsNotOpen() {
        model.answerSavePrompt(true);

        assertFalse(model.isSaveRequested());
        assertFalse(model.isMainMenuRequested());
    }

    private void openSavePrompt() {
        model.setGameState(new SavePromptState());
    }
}
