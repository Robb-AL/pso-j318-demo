package model;

public class Geyser extends Obstacle {
    private static final int CONTACT_DAMAGE = 1;

    private final double activeDuration;
    private final double inactiveDuration;
    private boolean active;
    private double phaseTimer = 0.0;

    public Geyser(double x, double y, double width, double height,
                  double activeDuration, double inactiveDuration, boolean initiallyActive) {
        super(x, y, width, height);
        this.activeDuration = activeDuration;
        this.inactiveDuration = inactiveDuration;
        this.active = initiallyActive;
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime <= 0.0 || activeDuration <= 0.0 || inactiveDuration <= 0.0) {
            return;
        }
        phaseTimer += deltaTime;
        double currentLimit = active ? activeDuration : inactiveDuration;
        while (phaseTimer >= currentLimit) {
            phaseTimer -= currentLimit;
            active = !active;
            currentLimit = active ? activeDuration : inactiveDuration;
        }
    }

    @Override
    public void onPlayerContact(Player player) {
        if (active && player != null) {
            player.takeDamage(CONTACT_DAMAGE);
        }
    }

    public boolean isActive() {
        return active;
    }
}
