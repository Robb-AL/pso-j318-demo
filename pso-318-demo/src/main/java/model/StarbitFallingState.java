package model;

/**
 * Stato "in caduta" dello starbit (US-15): si muove con vx e vy, fa danno al player
 * e, quando tocca il suolo, passa a {@link StarbitGroundedState}.
 */
public class StarbitFallingState implements StarbitState {
    private static final int CONTACT_DAMAGE = 1;

    @Override
    public void update(Starbit starbit, double deltaTime) {
        if (deltaTime <= 0.0 || starbit.isRemoved()) {
            return;
        }
        double nextY = starbit.getY() + starbit.getVy() * deltaTime;
        if (hasLanded(starbit, nextY)) {
            landOnGround(starbit);
            return;
        }
        starbit.setX(starbit.getX() + starbit.getVx() * deltaTime);
        starbit.setY(nextY);
    }

    public void update(Starbit starbit, double deltaTime, TerrainMap terrainMap) {
        if (deltaTime <= 0.0 || starbit.isRemoved()) {
            return;
        }

        double previousBottomY = starbit.getY() + starbit.getHeight();

        double nextY = starbit.getY() + starbit.getVy() * deltaTime;
        double nextX = starbit.getX() + starbit.getVx() * deltaTime;

        TerrainSurface landingSurface = null;

        for (TerrainSurface surface : terrainMap.getSurfaces()) {

            double centerX = nextX + starbit.getWidth() / 2.0;
            boolean horizontalOverlap =
                    centerX >= surface.getX()
                            && centerX <= surface.getX() + surface.getWidth();

            boolean crossedSurface =
                    previousBottomY <= surface.getY()
                            && nextY + starbit.getHeight() >= surface.getY();

            if (horizontalOverlap && crossedSurface) {
                if (landingSurface == null
                        || surface.getY() < landingSurface.getY()) {
                    landingSurface = surface;
                }
            }
        }

        if (landingSurface != null) {
            double landingY = landingSurface.getY() - starbit.getHeight();

            double timeToGround = (starbit.getVy() > 0.0)
                    ? (landingY - starbit.getY()) / starbit.getVy()
                    : 0.0;

            starbit.setX(starbit.getX() + starbit.getVx() * timeToGround);
            starbit.setY(landingY);
            starbit.setState(new StarbitGroundedState());
            return;
        }

        starbit.setX(nextX);
        starbit.setY(nextY);
        if (starbit.getY() >= terrainMap.getBottomY()) {
            starbit.markRemoved();
        }
    }

    @Override
    public void onPlayerContact(Starbit starbit, Player player) {
        if (starbit.isRemoved() || player == null) {
            return;
        }
        player.takeDamage(CONTACT_DAMAGE);
        starbit.markRemoved();
    }

    @Override
    public boolean isCollectible() {
        return false;
    }

    /**
     * Unico punto che decide se lo starbit ha toccato il suolo.
     * Con la nuova mappa (Composite) basterà cambiare questo metodo.
     */
    private boolean hasLanded(Starbit starbit, double nextY) {
        return nextY + starbit.getHeight() >= starbit.getGroundY();
    }

    /** Appoggia lo starbit esattamente sul suolo e lo fa diventare collezionabile. */
    private void landOnGround(Starbit starbit) {
        double landingY = starbit.getGroundY() - starbit.getHeight();
        double timeToGround = (starbit.getVy() > 0.0)
                ? (landingY - starbit.getY()) / starbit.getVy()
                : 1.0;
        starbit.setX(starbit.getX() + starbit.getVx() * timeToGround);
        starbit.setY(landingY);
        starbit.setState(new StarbitGroundedState());
    }
}
