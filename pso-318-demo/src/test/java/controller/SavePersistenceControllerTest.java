package controller;

import model.LevelModel;
import model.Player;
import model.SaveData;
import model.SavePromptState;
import model.SaveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.ScreenNavigator;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/** US-28: persistenza effettiva tramite SaveRepository alla conferma del salvataggio. */
class SavePersistenceControllerTest {

    private LevelModel model;
    private InMemorySaveRepository repository;
    private GameController controller;

    private static class InMemorySaveRepository implements SaveRepository {
        private SaveData stored;

        @Override
        public boolean hasSaveFile() {
            return stored != null;
        }

        @Override
        public SaveData loadSave() {
            return stored;
        }

        @Override
        public void save(SaveData saveData) {
            this.stored = saveData;
        }
    }

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 4, 4, 9);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        model.setCurrentLevelIndex(1);
        model.setGameState(new SavePromptState());

        repository = new InMemorySaveRepository();
        ScreenNavigator stubNavigator = new ScreenNavigator() {
            @Override public void showMainMenu() {}
            @Override public void startNewGame() {}
            @Override public void startLoadedGame(SaveData saveData) {}
            @Override public void restartLevel(int remainingLives) {}
            @Override public void exitApplication() {}
        };
        controller = new GameController(model, stubNavigator, repository);
    }

    @Test
    void shouldPersistSaveDataWhenPlayerConfirmsSave() {
        controller.onSaveClicked();
        controller.onTick(0.016);

        assertTrue(repository.hasSaveFile());
        SaveData saved = repository.loadSave();
        assertNotNull(saved);
        assertEquals(2, saved.getNextLevelIndex());
        assertEquals(4, saved.getRemainingLives());
        assertEquals(9, saved.getRemainingStarbits());
    }

    @Test
    void shouldNotPersistSaveDataWhenPlayerDeclinesSave() {
        controller.onDontSaveClicked();
        controller.onTick(0.016);

        assertFalse(repository.hasSaveFile());
        assertNull(repository.loadSave());
    }
}

