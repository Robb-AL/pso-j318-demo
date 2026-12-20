package model;

/**
 * Stato "a terra" dello starbit (US-15): non si muove, non fa danno, è collezionabile
 * e sparisce dopo {@link #LIFETIME_SECONDS} secondi.
 * US-16: al contatto con il player viene raccolto (+1 al contatore) e rimosso dalla mappa.
 */
public class StarbitGroundedState implements StarbitState {
    private static final double LIFETIME_SECONDS = 10.0;
    private static final int STARBIT_VALUE = 1;

    private double elapsed = 0.0;

    @Override
    public void update(Starbit starbit, double deltaTime) {
        elapsed += deltaTime;
        if (elapsed >= LIFETIME_SECONDS) {
            starbit.markRemoved();
        }
    }

    @Override
    public void onPlayerContact(Starbit starbit, Player player) {
        // A terra non fa danno: viene raccolto una sola volta
        if (starbit.isRemoved() || player == null) {
            return;
        }
        collect(starbit, player);
    }

    /** Raccolta (US-16): +1 al contatore del player e lo starbit sparisce dalla mappa. */
    private void collect(Starbit starbit, Player player) {
        player.addStarbits(STARBIT_VALUE);
        starbit.markRemoved();
    }

    @Override
    public boolean isCollectible() {
        return true;
    }

    public double getElapsed() {
        return elapsed;
    }
}
