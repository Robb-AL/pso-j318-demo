package controller;

import model.LevelModel;
import model.Player;
import model.SaveData;
import model.SavePromptState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.ScreenNavigator;

import static org.junit.jupiter.api.Assertions.*;

/** US-25: risposta del giocatore al prompt di salvataggio. */
class SavePromptControllerTest {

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
        model.setGameState(new SavePromptState());
    }

    @Test
    void shouldRequestSaveAndReturnToMenuWhenSaveIsClicked() {
        controller.onSaveClicked();
        controller.onTick(0.016);

        assertTrue(model.isSaveRequested());
        assertEquals(1, showMenuCallCount);
    }

    @Test
    void shouldReturnToMenuWithoutSavingWhenDontSaveIsClicked() {
        controller.onDontSaveClicked();
        controller.onTick(0.016);

        assertFalse(model.isSaveRequested());
        assertEquals(1, showMenuCallCount);
    }

    @Test
    void shouldIgnorePauseWhileSavePromptIsOpen() {
        controller.onPausePressed();

        assertFalse(model.isPaused());
        assertTrue(model.isSavePrompt());
    }
}
