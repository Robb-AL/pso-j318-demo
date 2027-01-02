package controller;

import model.MainMenuModel;
import model.SaveData;
import model.SaveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.ScreenNavigator;

import static org.junit.jupiter.api.Assertions.*;

class MainMenuControllerTest {

    private boolean newGameStarted;
    private SaveData loadedGameData;
    private boolean applicationExited;
    private ScreenNavigator stubNavigator;

    @BeforeEach
    void setUp() {
        newGameStarted = false;
        loadedGameData = null;
        applicationExited = false;

        stubNavigator = new ScreenNavigator() {
            @Override
           public void restartLevel(int remainingLives) {
            }

            @Override
            public void showMainMenu() {
            }

            @Override
            public void startNewGame() {
                newGameStarted = true;
            }

            @Override
            public void startLoadedGame(SaveData saveData) {
                loadedGameData = saveData;
            }

            @Override
            public void exitApplication() {
                applicationExited = true;
            }
        };
    }

    @Test
    void shouldStartNewGameWhenNewGameClicked() {
        MainMenuModel model = new MainMenuModel(createRepository(false, null));
        MainMenuController controller = new MainMenuController(model, stubNavigator);

        controller.onNewGameClicked();

        assertTrue(newGameStarted);
    }

    @Test
    void shouldStartLoadedGameWhenSaveExistsAndLoadGameClicked() {
        SaveData saved = new SaveData(2, 3);
        MainMenuModel model = new MainMenuModel(createRepository(true, saved));
        MainMenuController controller = new MainMenuController(model, stubNavigator);

        controller.onLoadGameClicked();

        assertSame(saved, loadedGameData);
    }

    @Test
    void shouldNotLoadGameWhenNoSaveExists() {
        MainMenuModel model = new MainMenuModel(createRepository(false, null));
        MainMenuController controller = new MainMenuController(model, stubNavigator);

        controller.onLoadGameClicked();

        assertNull(loadedGameData);
    }

    @Test
    void shouldExitApplicationWhenExitClicked() {
        MainMenuModel model = new MainMenuModel(createRepository(false, null));
        MainMenuController controller = new MainMenuController(model, stubNavigator);

        controller.onExitClicked();

        assertTrue(applicationExited);
    }

    private SaveRepository createRepository(boolean hasSave, SaveData data) {
        return new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return hasSave;
            }

            @Override
            public SaveData loadSave() {
                return data;
            }

            @Override
            public void save(SaveData saveData) {
            }
        };
    }
}
