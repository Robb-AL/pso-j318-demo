package model;

public class ExtraLifeCreator extends CollectibleCreator {
    private int nextId =1;

    @Override
    protected Collectible createCollectible(double x, double y, double width, double height) {
        String id = "extra_life_" + nextId++;
        return new ExtraLife(id, x, y, width, height);
    }
}

