package model;

public class StarbitFallingState implements StarbitState {

    @Override
    public void update(Starbit starbit, double deltaTime) {
        // stub fase rossa
    }

    @Override
    public void onPlayerContact(Starbit starbit, Player player) {
        // stub fase rossa
    }

    @Override
    public boolean isCollectible() {
        return false;
    }
}
