package model;

public abstract class CollectibleCreator {

    protected abstract Collectible createCollectible(double x, double y, double width, double height);

    public Collectible spawnCollectible(LevelModel model, double x, double y, double width, double height) {
        Collectible collectible = createCollectible(x, y, width, height);
        if (model != null) {
            model.addCollectible(collectible);
        }
        return collectible;
    }
}
