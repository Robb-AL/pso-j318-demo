package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** US-26: titoli di coda dopo l'ultimo livello e ritorno al menu allo scadere del timer. */
class CreditsStateTest {

    private static final double TOLERANCE = 1e-6;

    private LevelModel model;

    @BeforeEach
    void setUp() {
        model = createModel();
    }

    @Test
    void shouldNotBePaused() {
        assertFalse(new CreditsState(6.0).isPaused());
    }

    @Test
    void shouldShowCreditsAfterLastLevelIsCompleted() {
        model.setLastLevel(true);

        completeLevelAndAnswerPrompt(model, false);

        assertTrue(model.isCredits());
        assertInstanceOf(CreditsState.class, model.getGameState());
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void shouldShowCreditsOnlyWhenThereIsNoNextLevel() {
        LevelModel lastLevel = createModel();
        lastLevel.setLastLevel(true);
        model.setLastLevel(false);

        completeLevelAndAnswerPrompt(lastLevel, false);
        completeLevelAndAnswerPrompt(model, false);

        assertTrue(lastLevel.isCredits());
        assertFalse(model.isCredits());
        assertTrue(model.isMainMenuRequested());
    }

    @Test
    void shouldRememberSaveChoiceWhenCreditsAreShown() {
        model.setLastLevel(true);

        completeLevelAndAnswerPrompt(model, true);

        assertTrue(model.isCredits());
        assertTrue(model.isSaveRequested());
    }

    @Test
    void shouldDecrementRemainingTimeWithoutRequestingMenuBeforeExpiry() {
        CreditsState state = new CreditsState(6.0);
        model.setGameState(state);

        model.update(2.0);

        assertEquals(4.0, state.getRemainingTime(), TOLERANCE);
        assertTrue(model.isCredits());
        assertFalse(model.isMainMenuRequested());
    }

    @Test
    void shouldIgnoreNonPositiveDeltaTime() {
        CreditsState state = new CreditsState(6.0);
        model.setGameState(state);

        model.update(0.0);
        model.update(-1.0);

        assertEquals(6.0, state.getRemainingTime(), TOLERANCE);
    }

    @Test
    void shouldRequestMainMenuWhenTimerExpires() {
        model.setGameState(new CreditsState(LevelModel.DEFAULT_CREDITS_DURATION));

        model.update(LevelModel.DEFAULT_CREDITS_DURATION);

        assertTrue(model.isMainMenuRequested());
    }

    @Test
    void shouldReportCreditsProgressFromZeroToOne() {
        model.setGameState(new CreditsState(10.0));
        assertEquals(0.0, model.getCreditsProgress(), TOLERANCE);

        model.update(5.0);
        assertEquals(0.5, model.getCreditsProgress(), TOLERANCE);

        model.update(5.0);
        assertEquals(1.0, model.getCreditsProgress(), TOLERANCE);
    }

    @Test
    void shouldNotifyListenersAtEveryTickSoCreditsCanScroll() {
        model.setGameState(new CreditsState(10.0));
        int[] notifications = {0};
        model.addListener(updated -> notifications[0]++);

        model.update(1.0);
        model.update(1.0);

        assertEquals(2, notifications[0]);
    }

    private static LevelModel createModel() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        return new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    private static void completeLevelAndAnswerPrompt(LevelModel level, boolean save) {
        level.completeLevel();
        level.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);
        level.answerSavePrompt(save);
    }
}
