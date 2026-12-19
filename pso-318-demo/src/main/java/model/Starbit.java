package model;

import java.util.Objects;

/**
 * Context del pattern State (US-15): parte in caduta e delega update e contatto
 * allo stato corrente.
 */
public class Starbit extends Obstacle {
    private final double vx;
    private final double vy;
    private final double groundY;
    private StarbitState state = new StarbitFallingState();

    public Starbit(double x, double y, double width, double height,
                   double vx, double vy, double groundY) {
        super(x, y, width, height);
        this.vx = vx;
        this.vy = vy;
        this.groundY = groundY;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public double getGroundY() {
        return groundY;
    }

    public StarbitState getState() {
        return state;
    }

    public void setState(StarbitState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    public boolean isCollectible() {
        return state.isCollectible();
    }

    @Override
    public void update(double deltaTime) {
        state.update(this, deltaTime);
    }

    @Override
    public void onPlayerContact(Player player) {
        state.onPlayerContact(this, player);
    }

    public void update(double deltaTime, TerrainMap terrainMap) {
        if (terrainMap == null) {
            update(deltaTime);
            return;
        }

        if (state instanceof StarbitFallingState) {
            ((StarbitFallingState) state).update(this, deltaTime, terrainMap);
        } else {
            state.update(this, deltaTime);
        }
    }

}
