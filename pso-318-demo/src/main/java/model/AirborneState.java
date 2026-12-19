package model;

public class AirborneState implements VerticalState {

    @Override
    public void jump(Player player, double jumpImpulse) {
        // In aria il salto è bloccato (nessun doppio salto in aria)
    }
    @Override
    public void checkGroundCollision(Player player, double groundY) {
        double bottomY = player.getY() + player.getHeight();
        if (bottomY >= groundY && player.getVy() >= 0.0) {
            player.setY(groundY - player.getHeight());
            player.setVy(0.0);
            player.setVerticalState(new GroundedState());
        }
    }
    @Override
    public void updateVerticalPhysics(Player player, double gravity, double deltaTime) {
        // Applica gravità (y verso il basso -> vy aumenta positivamente) e sposta lungo y
        double newVy = player.getVy() + (gravity * deltaTime);
        player.setVy(newVy);
        player.setY(player.getY() + (newVy * deltaTime));
    }
}
