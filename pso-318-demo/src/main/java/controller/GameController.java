package controller;

import model.LevelModel;

public class GameController {
    private final LevelModel model;

    public GameController(LevelModel model) {
        this.model = model;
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
    }
}
