package model;

public class StarbitGroundedState implements StarbitState {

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

    public double getElapsed() {
        return 0.0;
    }
}