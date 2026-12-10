package controller;

import model.MainMenuModel;
import model.SaveData;
import view.ScreenNavigator;

public class MainMenuController {
    private final MainMenuModel model;
    private final ScreenNavigator navigator;

    public MainMenuController(MainMenuModel model, ScreenNavigator navigator) {
        this.model = model;
        this.navigator = navigator;
    }

    public void onNewGameClicked() {
        if (navigator != null) {
            navigator.startNewGame();
        }
    }

    public void onLoadGameClicked() {
        if (model.isSaveAvailable() && navigator != null) {
            SaveData saveData = model.loadSavedGame();
            if (saveData != null) {
                navigator.startLoadedGame(saveData);
            }
        }
    }

    public void onExitClicked() {
        if (navigator != null) {
            navigator.exitApplication();
        }
    }
}
