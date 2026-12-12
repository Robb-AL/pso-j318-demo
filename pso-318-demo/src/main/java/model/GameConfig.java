package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class GameConfig {
    private static GameConfig instance;

    public static final int DEFAULT_INITIAL_HEALTH = 4;
    public static final int DEFAULT_INITIAL_STARBITS = 0;
    public static final double DEFAULT_STARBIT_RAIN_FREQUENCY = 2.0;
    public static final double DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL = 1.0; // NUOVO
    public static final double DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL = 3.0; // NUOVO

    private int initialHealth;
    private int initialStarbits;
    private double starbitRainFrequency;
    private double starbitMinSpawnInterval; // NUOVO
    private double starbitMaxSpawnInterval; // NUOVO

    private GameConfig() {
        resetToDefaults();
    }

    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    public final void resetToDefaults() {
        this.initialHealth = DEFAULT_INITIAL_HEALTH;
        this.initialStarbits = DEFAULT_INITIAL_STARBITS;
        this.starbitRainFrequency = DEFAULT_STARBIT_RAIN_FREQUENCY;
        this.starbitMinSpawnInterval = DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL; // NUOVO
        this.starbitMaxSpawnInterval = DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL; // NUOVO
    }

    private void createDefaultFile(File file) throws IOException {
        Properties props = new Properties();
        props.setProperty("initialHealth", String.valueOf(DEFAULT_INITIAL_HEALTH));
        props.setProperty("initialStarbits", String.valueOf(DEFAULT_INITIAL_STARBITS));
        props.setProperty("starbitRainFrequency", String.valueOf(DEFAULT_STARBIT_RAIN_FREQUENCY));
        props.setProperty("starbitMinSpawnInterval", String.valueOf(DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL)); // NUOVO
        props.setProperty("starbitMaxSpawnInterval", String.valueOf(DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL)); // NUOVO

        try (FileOutputStream fos = new FileOutputStream(file)) {
            props.store(fos, "Configurazione parametri di bilanciamento del gioco");
        }
    }

    public void loadFromFile(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file di configurazione non può essere vuoto.");
        }

        File file = new File(filePath);
        if (!file.exists()) {
            createDefaultFile(file);
            return;
        }

        resetToDefaults();
        Properties props = new Properties();

        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);

            if (props.containsKey("initialHealth")) {
                int parsedHealth = Integer.parseInt(props.getProperty("initialHealth").trim());
                if (parsedHealth > 0) {
                    this.initialHealth = parsedHealth;
                }
            }

            if (props.containsKey("initialStarbits")) {
                int parsedStarbits = Integer.parseInt(props.getProperty("initialStarbits").trim());
                if (parsedStarbits >= 0) {
                    this.initialStarbits = parsedStarbits;
                }
            }

            if (props.containsKey("starbitRainFrequency")) {
                double parsedFreq = Double.parseDouble(props.getProperty("starbitRainFrequency").trim());
                if (parsedFreq > 0.0) {
                    this.starbitRainFrequency = parsedFreq;
                }
            }

            // intervalli di comparsa dei frammenti di stelle (US-13).
            // La coppia viene accettata solo se 0 < min <= max, altrimenti restano i default.
            double parsedMin = props.containsKey("starbitMinSpawnInterval")
                    ? Double.parseDouble(props.getProperty("starbitMinSpawnInterval").trim())
                    : DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL;
            double parsedMax = props.containsKey("starbitMaxSpawnInterval")
                    ? Double.parseDouble(props.getProperty("starbitMaxSpawnInterval").trim())
                    : DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL;
            if (parsedMin > 0.0 && parsedMax >= parsedMin) {
                this.starbitMinSpawnInterval = parsedMin;
                this.starbitMaxSpawnInterval = parsedMax;
            }
        } catch (NumberFormatException e) {
            throw new IOException("Formato numerico non valido nel file di configurazione: " + filePath, e);
        }
    }

    public int getInitialHealth() {
        return initialHealth;
    }

    public int getInitialStarbits() {
        return initialStarbits;
    }

    public double getStarbitRainFrequency() {
        return starbitRainFrequency;
    }

    public double getStarbitMinSpawnInterval() { // NUOVO
        return starbitMinSpawnInterval;
    }

    public double getStarbitMaxSpawnInterval() { // NUOVO
        return starbitMaxSpawnInterval;
    }
}