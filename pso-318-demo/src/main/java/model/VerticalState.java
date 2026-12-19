package model;

public interface VerticalState {
    void jump(Player player, double jumpImpulse);
    void checkGroundCollision(Player player, double groundY);
    void updateVerticalPhysics(Player player, double gravity, double deltaTime);
}
