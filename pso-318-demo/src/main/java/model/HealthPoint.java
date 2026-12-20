package model;

public class HealthPoint extends Collectible {
    private static final int HEALTH_BONUS = 1;

    public HealthPoint(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void onPlayerCollect(Player player) {
        if (!isCollected() && player != null) {
            player.heal(HEALTH_BONUS);
            markCollected();
        }
    }
}

