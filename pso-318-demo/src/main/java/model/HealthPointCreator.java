package model;

public class HealthPointCreator extends CollectibleCreator {

    @Override
    protected Collectible createCollectible(double x, double y, double width, double height) {
        return new HealthPoint(x, y, width, height);
    }
}

