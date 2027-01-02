package controller;

import model.LevelModel;
import model.FileSaveRepository;
import model.SaveRepository;
import java.io.IOException;
import view.ScreenNavigator;

public class GameController {
    private final LevelModel model;
    private final ScreenNavigator navigator;
    private final SaveRepository saveRepository;
    private boolean saveHandled;

    public GameController(LevelModel model) {
        this(model, null);
    }

    public GameController(LevelModel model, ScreenNavigator navigator) {
        this(model, navigator, new FileSaveRepository());
    }

    public GameController(LevelModel model, ScreenNavigator navigator, SaveRepository saveRepository) {
        this.model = model;
        this.navigator = navigator;
        this.saveRepository = saveRepository;
    }

    public void onLeftPressed() {
        model.setMovingLeft(true);
    }

    public void onLeftReleased() {
        model.setMovingLeft(false);
    }

    public void onRightPressed() {
        model.setMovingRight(true);
    }

    public void onRightReleased() {
        model.setMovingRight(false);
    }

    public void onJumpPressed() {
        model.jumpPlayer();
    }

    public void onTick(double deltaTime) {
        model.update(deltaTime);
        if (model.isSaveRequested() && !saveHandled && saveRepository != null) {
            saveHandled = true;
            try {
                saveRepository.save(model.createSaveData());
            } catch (IOException e) {
                System.err.println("Errore durante il salvataggio della partita: " + e.getMessage());
            }
        }

        if (model.consumeMainMenuRequest() && navigator != null) {
            navigator.showMainMenu();
            return;
        }
        if (model.consumeRestartRequest() && navigator != null) {
            navigator.restartLevel(model.getPlayer().getLives());
        }
    }

    public void onPausePressed() {
        if (model.isLevelCompleted() || model.isSavePrompt() || model.isCredits()
                || model.isOops() || model.isGameOver()) {
            return;
        }
        if (model.isPaused()) {
            model.resume();
        } else {
            model.pause();
        }
    }

    public void onResumeClicked() {
        model.resume();
    }

    public void onSaveClicked() {
        model.answerSavePrompt(true);
    }

    public void onDontSaveClicked() {
        model.answerSavePrompt(false);
    }

    public void onReturnToMenuClicked() {
        model.setMovingLeft(false);
        model.setMovingRight(false);
        if (navigator != null) {
            navigator.showMainMenu();
        }
    }
}
