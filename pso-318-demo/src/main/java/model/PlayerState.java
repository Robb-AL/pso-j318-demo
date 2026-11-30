package model;

public interface PlayerState {
    void jump(Player player, double jumpImpulse);

    void updateVerticalPhysics(Player player, double gravity, double deltaTime);
}
