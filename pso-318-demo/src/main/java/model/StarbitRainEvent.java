package model;

/**
 * Evento periodico "pioggia di frammenti" (US-14).
 * Alterna una pausa e una pioggia, e a ogni cambio di fase sostituisce
 * la strategia degli intervalli dello StarbitSpawner.
 */
public class StarbitRainEvent {
    private final StarbitSpawner spawner;
    private final SpawnIntervalStrategy normalStrategy;
    private final SpawnIntervalStrategy rainStrategy;
    private final double timeBetweenRains;
    private final double duration;

    private double elapsedTime;
    private boolean active;

    /**
     * @param spawner          generatore dei frammenti a cui cambiare strategia
     * @param normalStrategy   strategia usata fuori dall'evento
     * @param rainStrategy     strategia usata durante l'evento
     * @param timeBetweenRains secondi tra la fine di una pioggia e l'inizio della successiva
     * @param duration         durata della pioggia, in secondi
     */
    public StarbitRainEvent(StarbitSpawner spawner, SpawnIntervalStrategy normalStrategy,
                            SpawnIntervalStrategy rainStrategy, double timeBetweenRains, double duration) {
        if (spawner == null) {
            throw new IllegalArgumentException("Lo spawner dei frammenti non può essere null.");
        }
        if (normalStrategy == null || rainStrategy == null) {
            throw new IllegalArgumentException("Le strategie degli intervalli non possono essere null.");
        }
        if (timeBetweenRains <= 0.0 || duration <= 0.0) {
            throw new IllegalArgumentException("Pausa e durata della pioggia devono essere maggiori di zero.");
        }
        this.spawner = spawner;
        this.normalStrategy = normalStrategy;
        this.rainStrategy = rainStrategy;
        this.timeBetweenRains = timeBetweenRains;
        this.duration = duration;
    }

    /** Fa avanzare il timer e cambia fase ogni volta che quella corrente è finita. */
    public void update(double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }
        elapsedTime += deltaTime;
        while (elapsedTime >= currentPhaseLength()) {
            elapsedTime -= currentPhaseLength();
            switchPhase();
        }
    }

    public boolean isActive() {
        return active;
    }

    private double currentPhaseLength() {
        return active ? duration : timeBetweenRains;
    }

    private void switchPhase() {
        active = !active;
        spawner.setIntervalStrategy(active ? rainStrategy : normalStrategy);
    }
}
