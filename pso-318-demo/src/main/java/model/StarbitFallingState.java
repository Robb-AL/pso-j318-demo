package model;

/**
 * Stato "in caduta" dello starbit (US-15): si muove con vx e vy, fa danno al player
 * e, quando tocca il suolo, passa a {@link StarbitGroundedState}.
 * Con la mappa (US-29) atterra solo se il suo centro è sopra una superficie,
 * e viene rimosso quando esce dal fondo della mappa (per esempio in un fosso).
 */
public class StarbitFallingState implements StarbitState {
    private static final int CONTACT_DAMAGE = 1;

    // --- Senza mappa: suolo piatto a groundY ---

    @Override
    public void update(Starbit starbit, double deltaTime) {
        if (deltaTime <= 0.0 || starbit.isRemoved()) {
            return;
        }
        double nextY = starbit.getY() + starbit.getVy() * deltaTime;
        if (hasLanded(starbit, nextY)) {
            landOn(starbit, starbit.getGroundY());
            return;
        }
        starbit.setX(starbit.getX() + starbit.getVx() * deltaTime);
        starbit.setY(nextY);
    }

    // --- Con la mappa: terreno, piattaforme e fossi ---

    public void update(Starbit starbit, double deltaTime, TerrainMap terrainMap) {
        if (deltaTime <= 0.0 || starbit.isRemoved()) {
            return;
        }
        double nextX = starbit.getX() + starbit.getVx() * deltaTime;
        double nextY = starbit.getY() + starbit.getVy() * deltaTime;

        TerrainSurface landingSurface = findLandingSurface(starbit, nextX, nextY, terrainMap);
        if (landingSurface != null) {
            landOn(starbit, landingSurface.getY());
            return;
        }
        nextX = terrainMap.resolveHorizontalCollision(
                starbit.getX(), nextX, starbit.getY(), starbit.getWidth(), starbit.getHeight()
        );

        starbit.setX(nextX);
        starbit.setY(nextY);
        if (hasFallenOutOfMap(starbit, terrainMap)) {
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

    /** Suolo piatto: il bordo inferiore arriva a groundY. */
    private boolean hasLanded(Starbit starbit, double nextY) {
        return nextY + starbit.getHeight() >= starbit.getGroundY();
    }

    /**
     * La superficie più alta che lo starbit attraversa in questo frame
     * con il centro sopra di essa; null se non ne attraversa nessuna.
     */
    private TerrainSurface findLandingSurface(Starbit starbit, double nextX, double nextY,
                                              TerrainMap terrainMap) {
        double previousBottomY = starbit.getY() + starbit.getHeight();
        double nextBottomY = nextY + starbit.getHeight();
        TerrainSurface landingSurface = null;
        for (TerrainSurface surface : terrainMap.getSurfaces()) {
            boolean crossesTop = previousBottomY <= surface.getY() && nextBottomY >= surface.getY();
            if (crossesTop && isAboveSurface(starbit, nextX, surface)
                    && (landingSurface == null || surface.getY() < landingSurface.getY())) {
                landingSurface = surface;
            }
        }
        return landingSurface;
    }

    /** Lo starbit è sopra la superficie solo se lo è il suo centro, non un bordo. */
    private boolean isAboveSurface(Starbit starbit, double x, TerrainSurface surface) {
        double centerX = x + starbit.getWidth() / 2.0;
        return centerX >= surface.getX() && centerX <= surface.getX() + surface.getWidth();
    }

    /** Uscito dal fondo della mappa (per esempio in fondo a un fosso). */
    private boolean hasFallenOutOfMap(Starbit starbit, TerrainMap terrainMap) {
        return starbit.getY() >= terrainMap.getBottomY();
    }

    /** Appoggia lo starbit sulla superficie a quota surfaceY e lo fa diventare collezionabile. */
    private void landOn(Starbit starbit, double surfaceY) {
        double landingY = surfaceY - starbit.getHeight();
        double timeToSurface = (starbit.getVy() > 0.0)
                ? (landingY - starbit.getY()) / starbit.getVy()
                : 0.0;
        starbit.setX(starbit.getX() + starbit.getVx() * timeToSurface);
        starbit.setY(landingY);
        starbit.setState(new StarbitGroundedState());
    }
}
