package view;

import controller.MainMenuController;
import model.MainMenuModel;
import model.SaveData;
import model.SaveRepository;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class MainMenuViewTest {

    @Test
    void shouldContainAllThreeRequiredMenuButtons() {
        MainMenuModel model = new MainMenuModel(createRepository(false));
        MainMenuView view = new MainMenuView(model, 1280, 720);

        List<JButton> buttons = findButtons(view);

        assertEquals(3, buttons.size());
        assertTrue(buttons.stream().anyMatch(b -> b.getText().equalsIgnoreCase("Nuova Partita")));
        assertTrue(buttons.stream().anyMatch(b -> b.getText().equalsIgnoreCase("Carica Partita")));
        assertTrue(buttons.stream().anyMatch(b -> b.getText().equalsIgnoreCase("Chiudi Applicazione")));
    }

    @Test
    void shouldDisableLoadButtonWhenNoSaveExists() {
        MainMenuModel model = new MainMenuModel(createRepository(false));
        MainMenuView view = new MainMenuView(model, 1280, 720);

        JButton loadButton = findButtonByText(view, "Carica Partita");

        assertNotNull(loadButton);
        assertFalse(loadButton.isEnabled());
    }

    @Test
    void shouldEnableLoadButtonWhenSaveExists() {
        MainMenuModel model = new MainMenuModel(createRepository(true));
        MainMenuView view = new MainMenuView(model, 1280, 720);

        JButton loadButton = findButtonByText(view, "Carica Partita");

        assertNotNull(loadButton);
        assertTrue(loadButton.isEnabled());
    }

    @Test
    void shouldDelegateButtonClicksToController() {
        AtomicBoolean newGameCalled = new AtomicBoolean(false);
        AtomicBoolean loadGameCalled = new AtomicBoolean(false);
        AtomicBoolean exitCalled = new AtomicBoolean(false);

        MainMenuModel model = new MainMenuModel(createRepository(true));
        MainMenuView view = new MainMenuView(model, 1280, 720);

        ScreenNavigator dummyNavigator = new ScreenNavigator() {
            @Override
            public void restartLevel(int remainingLives){
            }

            @Override
            public void showMainMenu() {}

            @Override
            public void startNewGame() {
                newGameCalled.set(true);
            }

            @Override
            public void startLoadedGame(SaveData saveData) {
                loadGameCalled.set(true);
            }

            @Override
            public void exitApplication() {
                exitCalled.set(true);
            }
        };

        MainMenuController controller = new MainMenuController(model, dummyNavigator);
        view.setController(controller);

        findButtonByText(view, "Nuova Partita").doClick();
        findButtonByText(view, "Carica Partita").doClick();
        findButtonByText(view, "Chiudi Applicazione").doClick();

        assertTrue(newGameCalled.get());
        assertTrue(loadGameCalled.get());
        assertTrue(exitCalled.get());
    }

    private SaveRepository createRepository(boolean hasSave) {
        return new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return hasSave;
            }

            @Override
            public SaveData loadSave() {
                return hasSave ? new SaveData(1, 5) : null;
            }

            @Override
            public void save(SaveData saveData) {
            }
        };
    }

    private List<JButton> findButtons(Component root) {
        List<JButton> result = new ArrayList<>();
        if (root instanceof JButton button) {
            result.add(button);
        } else if (root instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(findButtons(child));
            }
        }
        return result;
    }

    private JButton findButtonByText(Component root, String text) {
        return findButtons(root).stream()
                .filter(b -> b.getText().equalsIgnoreCase(text))
                .findFirst()
                .orElse(null);
    }
}
