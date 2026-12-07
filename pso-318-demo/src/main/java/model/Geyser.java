package model;

public class Geyser extends Obstacle {
    private boolean active; public Geyser(double x, double y, double width, double height, double activeDuration, double inactiveDuration, boolean initiallyActive) {
        super(x, y, width, height); this.active = initiallyActive;
    }

    @Override
    public void update(double deltaTime) {
        // Fase rossa: non implementato
    }
    @Override
    public void onPlayerContact(Player player) {
        //fase rossa
    }
    public boolean isActive() {
        return active; }
}
