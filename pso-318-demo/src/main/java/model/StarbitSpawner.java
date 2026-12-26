package model;

import java.util.Random;

/**
 * Genera periodicamente frammenti di stelle che cadono dal cielo.
 * Ricopre due ruoli:
 * - Context del pattern Strategy: delega a SpawnIntervalStrategy il calcolo dell'intervallo;
 * - Client del pattern Factory Method: crea i frammenti tramite un ObstacleCreator.
 */
public class StarbitSpawner {
    private final ObstacleCreator creator;
    private final Random random;
    private final double starbitSize;
    private final double spawnY;
    private final double horizontalRange;

    private SpawnIntervalStrategy intervalStrategy;
    private double elapsedTime;
    private double nextInterval;

    /**
     * @param creator          factory dei frammenti (tipicamente StarbitCreator)
     * @param intervalStrategy strategia per il calcolo degli intervalli di comparsa
     * @param random           generatore usato per la posizione orizzontale di comparsa
     * @param starbitSize     lato del frammento
     * @param spawnY           quota (y) da cui compaiono i frammenti
     * @param horizontalRange  distanza massima, a destra o a sinistra del giocatore, del punto di comparsa
     */
    public StarbitSpawner(ObstacleCreator creator, SpawnIntervalStrategy intervalStrategy,
                          Random random, double starbitSize, double spawnY, double horizontalRange) {
        if (creator == null) {
            throw new IllegalArgumentException("Il creator dei frammenti non può essere null.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Il generatore di numeri casuali non può essere null.");
        }
        this.creator = creator;
        this.random = random;
        this.starbitSize = starbitSize;
        this.spawnY = spawnY;
        this.horizontalRange = horizontalRange;
        setIntervalStrategy(intervalStrategy);
    }

    /**
     * Fa avanzare il timer e genera un frammento ogni volta che l'intervallo corrente scade.
     * Dopo ogni comparsa chiede alla strategia un nuovo intervallo.
     */
    public void update(LevelModel model, double deltaTime) {
        if (model == null || deltaTime <= 0.0) {
            return;
        }
        elapsedTime += deltaTime;
        while (elapsedTime >= nextInterval) {
            elapsedTime -= nextInterval;
            spawnStarbit(model);
            nextInterval = intervalStrategy.nextInterval();
        }
    }

    public void reset() {
        this.elapsedTime = 0.0;
        this.nextInterval = intervalStrategy.nextInterval();
    }

    /**
     * Sostituisce la strategia a runtime (es. durante l'evento "pioggia di frammenti").
     * L'intervallo già in corso viene mantenuto; la nuova strategia vale dalla prossima comparsa.
     */
    public void setIntervalStrategy(SpawnIntervalStrategy intervalStrategy) {
        if (intervalStrategy == null) {
            throw new IllegalArgumentException("La strategia degli intervalli non può essere null.");
        }
        boolean firstStrategy = this.intervalStrategy == null;
        this.intervalStrategy = intervalStrategy;
        if (firstStrategy) {
            this.nextInterval = intervalStrategy.nextInterval();
        }
    }

    public double getNextInterval() {
        return nextInterval;
    }

    private void spawnStarbit(LevelModel model) {
        double playerX = model.getPlayer().getX();
        double offset = (random.nextDouble() * 2.0 - 1.0) * horizontalRange;
        double maxX = model.getWorldWidth() - starbitSize;
        double x = Math.max(0.0, Math.min(playerX + offset, maxX));
        creator.spawnObstacle(model, x, spawnY, starbitSize, starbitSize);
    }
}