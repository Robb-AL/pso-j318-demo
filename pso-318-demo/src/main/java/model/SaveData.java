package model;

public class SaveData {
    private final int nextLevelIndex;
    private final int remainingLives;

    public SaveData(int nextLevelIndex, int remainingLives) {
        this.nextLevelIndex = nextLevelIndex;
        this.remainingLives = remainingLives;
    }

    public int getNextLevelIndex() {
        return nextLevelIndex;
    }

    public int getRemainingLives() {
        return remainingLives;
    }
}
