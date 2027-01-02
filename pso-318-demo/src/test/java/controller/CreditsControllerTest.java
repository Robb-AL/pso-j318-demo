package controller;

import model.CreditsState;
import model.LevelModel;
import model.Player;
import model.SaveData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.ScreenNavigator;

import static org.junit.jupiter.api.Assertions.*;

/** US-26: dall'ultimo livello al menu principale, passando per i titoli di coda. */
class CreditsControllerTest {

    private LevelModel model;
    private GameController controller;
    private int showMenuCallCount;

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        showMenuCallCount = 0;
        controller = new GameController(model, new ScreenNavigator() {
            @Override public void showMainMenu() { showMenuCallCount++; }
            @Override public void startNewGame() {}
            @Override public void startLoadedGame(SaveData saveData) {}
            @Override public void restartLevel(int remainingLives) {}
            @Override public void exitApplication() {}
        });
    }

    @Test
    void shouldReturnToMenuOnlyWhenCreditsTimerExpires() {
        model.setLastLevel(true);
        model.completeLevel();
        controller.onTick(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);
        controller.onDontSaveClicked();

        controller.onTick(LevelModel.DEFAULT_CREDITS_DURATION - 1.0);
        assertEquals(0, showMenuCallCount);

        controller.onTick(1.0);
        assertEquals(1, showMenuCallCount);
    }

    @Test
    void shouldIgnorePauseDuringCredits() {
        model.setGameState(new CreditsState(6.0));

        controller.onPausePressed();

        assertFalse(model.isPaused());
        assertTrue(model.isCredits());
    }
}
