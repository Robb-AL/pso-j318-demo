package model;

public interface StarbitState {
    void update(Starbit starbit, double deltaTime);
    void onPlayerContact(Starbit starbit, Player player);
    boolean isCollectible();
}
