package model;

public class CarnivorousPlantCreator extends ObstacleCreator {

    @Override
    protected Obstacle createObstacle(double x, double y, double width, double height) {
        return new CarnivorousPlant(x, y, width, height);
    }
}