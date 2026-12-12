package model;

import model.GameConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class GameConfigTest {

    @Test
    public void testSingletonInstanceUniqueness() {
        GameConfig firstInstance = GameConfig.getInstance();
        GameConfig secondInstance = GameConfig.getInstance();

        assertNotNull(firstInstance, "L'istanza di GameConfig non deve essere null.");
        assertSame(firstInstance, secondInstance, "getInstance() deve restituire sempre la stessa istanza.");
    }

    @Test
    public void testLoadExternalConfiguration(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("config.properties").toFile();
        try (FileWriter writer = new FileWriter(configFile)) {
            writer.write("initialHealth=5\n");
            writer.write("initialStarbits=10\n");
            writer.write("starbitRainFrequency=2.5\n");
        }

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(5, config.getInitialHealth(), "La salute iniziale deve corrispondere a quella configurata.");
        assertEquals(10, config.getInitialStarbits(), "I frammenti iniziali devono corrispondere a quelli configurati.");
        assertEquals(2.5, config.getStarbitRainFrequency(), 0.001, "La frequenza della pioggia di stelle deve corrispondere a quella configurata.");
    }
    //US-13: intervalli di comparsa dei frammenti di stelle

    private File writeConfig(Path dir, String... lines) throws IOException {
        File configFile = dir.resolve("config.properties").toFile();
        try (FileWriter writer = new FileWriter(configFile)) {
            for (String line : lines) {
                writer.write(line + "\n");
            }
        }
        return configFile;
    }

    @Test
    public void testLoadStarFragmentSpawnIntervals(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starFragmentMinSpawnInterval=0.5",
                "starFragmentMaxSpawnInterval=4.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(0.5, config.getStarFragmentMinSpawnInterval(), 0.001, "L'intervallo minimo deve corrispondere a quello configurato.");
        assertEquals(4.0, config.getStarFragmentMaxSpawnInterval(), 0.001, "L'intervallo massimo deve corrispondere a quello configurato.");
    }

    @Test
    public void testMissingSpawnIntervalsFallBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir, "initialHealth=5");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL, config.getStarFragmentMinSpawnInterval(), 0.001);
        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL, config.getStarFragmentMaxSpawnInterval(), 0.001);
    }

    @Test
    public void testMinGreaterThanMaxFallsBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starFragmentMinSpawnInterval=5.0",
                "starFragmentMaxSpawnInterval=2.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL, config.getStarFragmentMinSpawnInterval(), 0.001);
        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL, config.getStarFragmentMaxSpawnInterval(), 0.001);
    }

    @Test
    public void testNonPositiveSpawnIntervalFallsBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starFragmentMinSpawnInterval=0",
                "starFragmentMaxSpawnInterval=3.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL, config.getStarFragmentMinSpawnInterval(), 0.001);
        assertEquals(GameConfig.DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL, config.getStarFragmentMaxSpawnInterval(), 0.001);
    }

    @Test
    public void testDefaultFileContainsSpawnIntervals(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("nuovo-config.properties").toFile();

        GameConfig.getInstance().loadFromFile(configFile.getAbsolutePath());

        java.util.Properties props = new java.util.Properties();
        try (java.io.FileInputStream fis = new java.io.FileInputStream(configFile)) {
            props.load(fis);
        }
        assertEquals(String.valueOf(GameConfig.DEFAULT_STAR_FRAGMENT_MIN_SPAWN_INTERVAL), props.getProperty("starFragmentMinSpawnInterval"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_STAR_FRAGMENT_MAX_SPAWN_INTERVAL), props.getProperty("starFragmentMaxSpawnInterval"));
    }
}
