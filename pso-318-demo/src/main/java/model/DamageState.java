package model;

public interface DamageState {
    void takeDamage(Player player, int amount);
    void update(Player player, double deltaTime);
    boolean isInvulnerable();
}
