package model;

public class StarbitGroundedState implements StarbitState {
    private double elapsed = 0.0;

    @Override
    public void update(Starbit starbit, double deltaTime) {
        elapsed += deltaTime;
        if (elapsed >= 10.0) {
            starbit.markRemoved();
        }
    }

    @Override
    public void onPlayerContact(Starbit starbit, Player player) {
        // a terra non fa danno
    }

    @Override
    public boolean isCollectible() {
        return true;
    }

    public double getElapsed() {
        return elapsed;
    }
}
