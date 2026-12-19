package model;

public class GroundedState implements VerticalState {

    @Override
    public void jump(Player player, double jumpImpulse) {
        // Assumendo y verso il basso, il salto imprime velocità verso l'alto (negativa)
        player.setVy(-Math.abs(jumpImpulse));
        player.setVerticalState(new AirborneState());
    }
    @Override
    public void checkGroundCollision(Player player, double groundY) {
        double bottomY = player.getY() + player.getHeight();
        if (bottomY < groundY) {
            player.setVerticalState(new AirborneState());
        }
    }
    @Override
    public void updateVerticalPhysics(Player player, double gravity, double deltaTime) {
        // A terra non si accumula velocità verticale di caduta
        player.setVy(0.0);
    }
}
