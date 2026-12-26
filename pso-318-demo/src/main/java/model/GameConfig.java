package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class GameConfig {
    private static GameConfig instance;

    public static final int DEFAULT_INITIAL_HEALTH = 4;
    public static final int DEFAULT_INITIAL_LIVES = 5;
    public static final int DEFAULT_INITIAL_STARBITS = 0;

    public static final double DEFAULT_GRAVITY = 500.0;
    public static final double DEFAULT_MOVE_SPEED = 250.0;
    public static final double DEFAULT_JUMP_IMPULSE = 500.0;
    public static final double DEFAULT_INVULNERABILITY_DURATION = 3.0;

    public static final double DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY = 1.0;
    public static final double DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY = 3.0;

    // US-14: evento "pioggia di frammenti" (secondi tra due piogge, durata, moltiplicatore di frequenza)
    public static final double DEFAULT_STARBIT_RAIN_INTERVAL = 15.0;
    public static final double DEFAULT_STARBIT_RAIN_DURATION = 6.0;
    public static final double DEFAULT_STARBIT_RAIN_FREQUENCY_MULTIPLIER = 5.0;

    private int initialHealth;
    private int initialLives;
    private int initialStarbits;

    private double gravity;
    private double moveSpeed;
    private double jumpImpulse;
    private double invulnerabilityDuration;

    private double starbitMinSpawnFrequency;
    private double starbitMaxSpawnFrequency;

    private double starbitRainInterval;
    private double starbitRainDuration;
    private double starbitRainFrequencyMultiplier;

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
        this.initialLives = DEFAULT_INITIAL_LIVES;
        this.initialStarbits = DEFAULT_INITIAL_STARBITS;

        this.gravity = DEFAULT_GRAVITY;
        this.moveSpeed = DEFAULT_MOVE_SPEED;
        this.jumpImpulse = DEFAULT_JUMP_IMPULSE;
        this.invulnerabilityDuration = DEFAULT_INVULNERABILITY_DURATION;

        this.starbitMinSpawnFrequency = DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY;
        this.starbitMaxSpawnFrequency = DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY;

        this.starbitRainInterval = DEFAULT_STARBIT_RAIN_INTERVAL;
        this.starbitRainDuration = DEFAULT_STARBIT_RAIN_DURATION;
        this.starbitRainFrequencyMultiplier = DEFAULT_STARBIT_RAIN_FREQUENCY_MULTIPLIER;
    }

    private void createDefaultFile(File file) throws IOException {
        Properties props = new Properties();
        props.setProperty("initialHealth", String.valueOf(DEFAULT_INITIAL_HEALTH));
        props.setProperty("initialLives", String.valueOf(DEFAULT_INITIAL_LIVES));
        props.setProperty("initialStarbits", String.valueOf(DEFAULT_INITIAL_STARBITS));

        props.setProperty("gravity", String.valueOf(DEFAULT_GRAVITY));
        props.setProperty("moveSpeed", String.valueOf(DEFAULT_MOVE_SPEED));
        props.setProperty("jumpImpulse", String.valueOf(DEFAULT_JUMP_IMPULSE));
        props.setProperty("invulnerabilityDuration", String.valueOf(DEFAULT_INVULNERABILITY_DURATION));

        props.setProperty("starbitMinSpawnFrequency", String.valueOf(DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY));
        props.setProperty("starbitMaxSpawnFrequency", String.valueOf(DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY));

        props.setProperty("starbitRainInterval", String.valueOf(DEFAULT_STARBIT_RAIN_INTERVAL));
        props.setProperty("starbitRainDuration", String.valueOf(DEFAULT_STARBIT_RAIN_DURATION));
        props.setProperty("starbitRainFrequencyMultiplier", String.valueOf(DEFAULT_STARBIT_RAIN_FREQUENCY_MULTIPLIER));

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

            if (props.containsKey("initialLives")) {
                int parsedLives = Integer.parseInt(props.getProperty("initialLives").trim());
                if (parsedLives > 0) {
                    this.initialLives = parsedLives;
                }
            }

            if (props.containsKey("initialStarbits")) {
                int parsedStarbits = Integer.parseInt(props.getProperty("initialStarbits").trim());
                if (parsedStarbits >= 0) {
                    this.initialStarbits = parsedStarbits;
                }
            }

            // frequenze di caduta dei frammenti di stelle (US-13), in frammenti al secondo.
            // La coppia viene accettata solo se 0 < min <= max, altrimenti restano i default.
            double parsedMin = props.containsKey("starbitMinSpawnFrequency")
                    ? Double.parseDouble(props.getProperty("starbitMinSpawnFrequency").trim())
                    : DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY;
            double parsedMax = props.containsKey("starbitMaxSpawnFrequency")
                    ? Double.parseDouble(props.getProperty("starbitMaxSpawnFrequency").trim())
                    : DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY;
            if (parsedMin > 0.0 && parsedMax >= parsedMin) {
                this.starbitMinSpawnFrequency = parsedMin;
                this.starbitMaxSpawnFrequency = parsedMax;
            }

            // evento "pioggia di frammenti" (US-14): un valore non valido lascia il default
            if (props.containsKey("starbitRainInterval")) {
                double parsedInterval = Double.parseDouble(props.getProperty("starbitRainInterval").trim());
                if (parsedInterval > 0.0) {
                    this.starbitRainInterval = parsedInterval;
                }
            }

            if (props.containsKey("starbitRainDuration")) {
                double parsedDuration = Double.parseDouble(props.getProperty("starbitRainDuration").trim());
                if (parsedDuration > 0.0) {
                    this.starbitRainDuration = parsedDuration;
                }
            }

            if (props.containsKey("starbitRainFrequencyMultiplier")) {
                double parsedFrequencyMultiplier = Double.parseDouble(props.getProperty("starbitRainFrequencyMultiplier").trim());
                if (parsedFrequencyMultiplier > 1.0) {
                    this.starbitRainFrequencyMultiplier = parsedFrequencyMultiplier;
                }
            }

            if (props.containsKey("gravity")) {
                double parsedGravity = Double.parseDouble(props.getProperty("gravity").trim());
                if (parsedGravity > 0.0) {
                    this.gravity = parsedGravity;
                }
            }

            if (props.containsKey("moveSpeed")) {
                double parsedMoveSpeed = Double.parseDouble(props.getProperty("moveSpeed").trim());
                if (parsedMoveSpeed > 0.0) {
                    this.moveSpeed = parsedMoveSpeed;
                }
            }

            if (props.containsKey("jumpImpulse")) {
                double parsedJumpImpulse = Double.parseDouble(props.getProperty("jumpImpulse").trim());
                if (parsedJumpImpulse > 0.0) {
                    this.jumpImpulse = parsedJumpImpulse;
                }
            }

            if (props.containsKey("invulnerabilityDuration")) {
                double parsedInvuln = Double.parseDouble(props.getProperty("invulnerabilityDuration").trim());
                if (parsedInvuln >= 0.0) {
                    this.invulnerabilityDuration = parsedInvuln;
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("Formato numerico non valido nel file di configurazione: " + filePath, e);
        }
    }

    public int getInitialHealth() {
        return initialHealth;
    }
    public int getInitialLives() {return initialLives;}
    public int getInitialStarbits() {
        return initialStarbits;
    }

    public double getGravity() {return gravity;}
    public double getMoveSpeed() {return moveSpeed;}
    public double getJumpImpulse() {return jumpImpulse;}
    public double getInvulnerabilityDuration() {return invulnerabilityDuration;}

    public double getStarbitMinSpawnFrequency() {
        return starbitMinSpawnFrequency;
    }
    public double getStarbitMaxSpawnFrequency() {
        return starbitMaxSpawnFrequency;
    }

    /**
     * Intervallo più breve tra due frammenti, in secondi: corrisponde alla frequenza massima.
     */
    public double getStarbitMinSpawnInterval() {
        return 1.0 / starbitMaxSpawnFrequency;
    }

    /**
     * Intervallo più lungo tra due frammenti, in secondi: corrisponde alla frequenza minima.
     */
    public double getStarbitMaxSpawnInterval() {
        return 1.0 / starbitMinSpawnFrequency;
    }

    /** Secondi di caduta normale tra una pioggia di frammenti e la successiva. */
    public double getStarbitRainInterval() {
        return starbitRainInterval;
    }
    /** Durata di una pioggia di frammenti, in secondi. */
    public double getStarbitRainDuration() {
        return starbitRainDuration;
    }
    /** Di quante volte aumenta la frequenza di caduta durante la pioggia (sempre maggiore di 1). */
    public double getStarbitRainFrequencyMultiplier() {
        return starbitRainFrequencyMultiplier;
    }
}