package model;

public abstract class ObstacleCreator {

    protected abstract Obstacle createObstacle(double x, double y, double width, double height);

    public Obstacle spawnObstacle(LevelModel model, double x, double y, double width, double height) {
        Obstacle obstacle = createObstacle(x, y, width, height);
        if (model != null) {
            model.addObstacle(obstacle);
        }
        return obstacle;
    }
}