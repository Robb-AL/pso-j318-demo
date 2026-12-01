package model;

public class CarnivorousPlant extends Obstacle {
    public CarnivorousPlant(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void onPlayerContact(Player player) {
        // TODO: implementare in fase verde
    }
}