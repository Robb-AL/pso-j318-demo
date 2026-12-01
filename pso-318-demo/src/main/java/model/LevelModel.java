package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class LevelModel {
    private final Player player;
    private final double groundY;
    private final double moveSpeed;
    private final double jumpImpulse;
    private final double gravity;

    private boolean movingLeft;
    private boolean movingRight;

    private final List<GameModelListener> listeners = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();

    public LevelModel(
            Player player,
            double groundY,
            double moveSpeed,
            double jumpImpulse,
            double gravity
    ) {
        this.player = player;
        this.groundY = groundY;
        this.moveSpeed = moveSpeed;
        this.jumpImpulse = jumpImpulse;
        this.gravity = gravity;
    }

    public void addListener(GameModelListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(GameModelListener listener) {
        listeners.remove(listener);
    }

    protected void notifyListeners() {
        for (GameModelListener listener : listeners) {
            listener.onModelUpdated(this);
        }
    }

    public void setMovingLeft(boolean movingLeft) {
        this.movingLeft = movingLeft;
        updateHorizontalVelocity();
    }

    public void setMovingRight(boolean movingRight) {
        this.movingRight = movingRight;
        updateHorizontalVelocity();
    }

    private void updateHorizontalVelocity() {
        if (movingLeft && !movingRight) {
            player.setVx(-moveSpeed);
        } else if (movingRight && !movingLeft) {
            player.setVx(moveSpeed);
        } else {
            player.setVx(0.0);
        }
    }

    public void jumpPlayer() {
        player.jump(jumpImpulse);
    }

    public void update(double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }

        // 1. Uniform horizontal linear motion
        double deltaX = player.getVx() * deltaTime;
        player.moveHorizontally(deltaX);

        // 2. Free fall motion
        player.updateVerticalPhysics(gravity, deltaTime);

        // 3. Ground collision
        resolveGroundCollision();

        // 4. Obstacle collisions
        resolveObstacleCollisions();

        // 5. Observer notification
        notifyListeners();
    }

    public void resolveGroundCollision() {
        // Assumendo (x, y) come vertice in alto a sinistra e y verso il basso:
        // la base del giocatore è a y + height, mentre il terreno è a groundY.
        double bottomY = player.getY() + player.getHeight();
        if (bottomY >= groundY && player.getVy() >= 0.0) {
            player.setY(groundY - player.getHeight());
            player.setVy(0.0);
            player.setGrounded(true);
        } else if (bottomY < groundY) {
            player.setGrounded(false);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public double getGroundY() {
        return groundY;
    }

    public void addObstacle(Obstacle obstacle) {
        if (obstacle != null) {
            obstacles.add(obstacle);
        }
    }

    public List<Obstacle> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    public void resolveObstacleCollisions() {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.intersects(player)) {
                obstacle.onPlayerContact(player);
            }
        }
    }
}
