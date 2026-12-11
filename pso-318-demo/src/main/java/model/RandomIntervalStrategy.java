package model;

import java.util.Random;

public class RandomIntervalStrategy implements SpawnIntervalStrategy {

    public RandomIntervalStrategy(double minInterval, double maxInterval, Random random) {
        //TDD: fase rossa
    }

    @Override
    public double nextInterval() {
        return -1.0;
        //TDD: fase rossa
    }

    public double getMinInterval() {
        return -1.0;
        //TDD: fase rossa
    }

    public double getMaxInterval() {
        return -1.0;
        //TDD: fase rossa
    }
}