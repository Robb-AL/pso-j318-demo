package model;

/**
 * Strategia concreta usata durante la "pioggia di frammenti" (US-14).
 * Parte dagli intervalli della caduta normale e li accorcia: con un moltiplicatore
 * maggiore di 1 la pioggia è sempre più fitta, e resta variabile come la caduta normale.
 */
public class RainIntervalStrategy implements SpawnIntervalStrategy {
    private final SpawnIntervalStrategy normalStrategy;
    private final double frequencyMultiplier;

    public RainIntervalStrategy(SpawnIntervalStrategy normalStrategy, double frequencyMultiplier) {
        if (normalStrategy == null) {
            throw new IllegalArgumentException("La strategia normale non può essere null.");
        }
        if (frequencyMultiplier <= 1.0) {
            throw new IllegalArgumentException("Il moltiplicatore di frequenza deve essere maggiore di 1.");
        }
        this.normalStrategy = normalStrategy;
        this.frequencyMultiplier = frequencyMultiplier;
    }

    @Override
    public double nextInterval() {
        return normalStrategy.nextInterval() / frequencyMultiplier;
    }
}
