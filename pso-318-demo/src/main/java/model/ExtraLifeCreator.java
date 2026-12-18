package model;

public class ExtraLifeCreator extends CollectibleCreator {

    @Override
    protected Collectible createCollectible(double x, double y, double width, double height) {
        return new ExtraLife(x, y, width, height);
    }
}

