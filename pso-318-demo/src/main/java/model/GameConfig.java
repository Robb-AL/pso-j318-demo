package model;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class GameConfig {
    private static GameConfig instance;

    private int initialHealth = 4;
    private int initialStarbits = 0;
    private double starbitRainFrequency = 1.0;

    private GameConfig() {}

    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    public void loadFromFile(String filePath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            props.load(fis);
            if (props.containsKey("initialHealth")) {
                this.initialHealth = Integer.parseInt(props.getProperty("initialHealth"));
            }
            if (props.containsKey("initialStarbits")) {
                this.initialStarbits = Integer.parseInt(props.getProperty("initialStarbits"));
            }
            if (props.containsKey("starbitRainFrequency")) {
                this.starbitRainFrequency = Double.parseDouble(props.getProperty("starbitRainFrequency"));
            }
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
}
