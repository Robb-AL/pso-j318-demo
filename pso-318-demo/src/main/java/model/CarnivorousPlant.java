package model;

public class CarnivorousPlant extends Obstacle {
    private static final int CONTACT_DAMAGE = 1;

    public CarnivorousPlant(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void onPlayerContact(Player player) {
        if (player != null) {
            player.takeDamage(CONTACT_DAMAGE);
        }
    }
}