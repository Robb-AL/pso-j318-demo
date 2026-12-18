package model;

public class StarbitFallingState implements StarbitState {

    @Override
    public void update(Starbit starbit, double deltaTime) {
        if (deltaTime <= 0.0 || starbit.isRemoved()) {
            return;
        }
        double groundY = starbit.getGroundY();
        double nextX = starbit.getX() + starbit.getVx() * deltaTime;
        double nextY = starbit.getY() + starbit.getVy() * deltaTime;
        if (nextY + starbit.getHeight() >= groundY) {
            double ratio = (starbit.getVy() > 0.0)
                    ? (groundY - starbit.getHeight() - starbit.getY()) / starbit.getVy()
                    : 1.0;
            nextX = starbit.getX() + starbit.getVx() * ratio;
            nextY = groundY - starbit.getHeight();
            starbit.setX(nextX);
            starbit.setY(nextY);
            starbit.setState(new StarbitGroundedState());
            return;
        }
        starbit.setX(nextX);
        starbit.setY(nextY);
    }

    @Override
    public void onPlayerContact(Starbit starbit, Player player) {
        if (!starbit.isRemoved() && player != null) {
            player.takeDamage(1);
            starbit.markRemoved();
        }
    }

    @Override
    public boolean isCollectible() {
        return false;
    }
}
