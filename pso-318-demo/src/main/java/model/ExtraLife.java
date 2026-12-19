package model;

public class ExtraLife extends Collectible {
    private static final int LIFE_BONUS = 1;

    public ExtraLife(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void onPlayerCollect(Player player) {
        if (!isCollected() && player != null) {
            player.addLife(LIFE_BONUS);
            markCollected();
        }
    }
}

