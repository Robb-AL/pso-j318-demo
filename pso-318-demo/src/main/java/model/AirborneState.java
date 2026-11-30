package model;

public class AirborneState implements PlayerState {

    @Override
    public void jump(Player player, double jumpImpulse) {
        // In aria il salto è bloccato (nessun doppio salto in aria)
    }

    @Override
    public void updateVerticalPhysics(Player player, double gravity, double deltaTime) {
        // Applica gravità (y verso il basso -> vy aumenta positivamente) e sposta lungo y
        double newVy = player.getVy() + (gravity * deltaTime);
        player.setVy(newVy);
        player.setY(player.getY() + (newVy * deltaTime));
    }
}
