package model;

public class SaveData {
    private final int nextLevelIndex;
    private final int remainingLives;
    private final int remainingStarbits;

    public SaveData(int nextLevelIndex, int remainingLives) {
        this(nextLevelIndex, remainingLives, 0);
    }

    public SaveData(int nextLevelIndex, int remainingLives, int remainingStarbits) {
        this.nextLevelIndex = nextLevelIndex;
        this.remainingLives = remainingLives;
        this.remainingStarbits = Math.max(0, remainingStarbits);
    }

    public int getNextLevelIndex() {
        return nextLevelIndex;
    }

    public int getRemainingLives() {
        return remainingLives;
    }

    public int getRemainingStarbits() {
        return remainingStarbits;
    }

}
