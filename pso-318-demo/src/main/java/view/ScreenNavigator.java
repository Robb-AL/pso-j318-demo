package view;

import model.SaveData;

public interface ScreenNavigator {
    void showMainMenu();
    void startNewGame();
    void startLoadedGame(SaveData saveData);
    void exitApplication();
    void restartLevel(int remainingLives);
}