package model;

import java.util.Random;

public class StarFragmentSpawner {

    public StarFragmentSpawner(ObstacleCreator creator, SpawnIntervalStrategy intervalStrategy,
                               Random random, double fragmentSize, double spawnY, double horizontalRange) {
        //TDD: fase rossa
    }

    public void update(LevelModel model, double deltaTime) {
        // Serve il throw: con il corpo vuoto alcuni test passerebbero già
        throw new UnsupportedOperationException("Non ancora implementato");
        //TDD: fase rossa
    }

    public void setIntervalStrategy(SpawnIntervalStrategy intervalStrategy) {
        //TDD: fase rossa
    }

    public double getNextInterval() {
        return -1.0;
        //TDD: fase rossa
    }
}