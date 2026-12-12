package model;

//Strategy: algoritmo che calcola l'intervallo (in secondi) prima della prossima comparsa.

@FunctionalInterface
public interface SpawnIntervalStrategy {
    double nextInterval();
}
