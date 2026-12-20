package model;

/**
 * Stato "a terra" dello starbit (US-15): non si muove, non fa danno, è collezionabile
 * (la raccolta arriva con la US-16) e sparisce dopo {@link #LIFETIME_SECONDS} secondi.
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
