package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class GameConfigTest {

    @BeforeEach
    void setUp() {
        GameConfig.getInstance().resetToDefaults();
    }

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
            writer.write("initialLives=5\n");
        }

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(5, config.getInitialHealth(), "La salute iniziale deve corrispondere a quella configurata.");
        assertEquals(10, config.getInitialStarbits(), "I frammenti iniziali devono corrispondere a quelli configurati.");
        assertEquals(5, config.getInitialLives(), "Le vite iniziali devono corrispondere a quelle configurate.");
    }

    @Test
    void shouldHaveDefaultPhysicsValues() {
        GameConfig config = GameConfig.getInstance();

        assertEquals(GameConfig.DEFAULT_GRAVITY, config.getGravity(), 1e-9);
        assertEquals(GameConfig.DEFAULT_MOVE_SPEED, config.getMoveSpeed(), 1e-9);
        assertEquals(GameConfig.DEFAULT_JUMP_IMPULSE, config.getJumpImpulse(), 1e-9);
    }

    @Test
    void shouldWriteDefaultPhysicsValuesWhenCreatingConfigFile(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("config.properties").toFile();
        GameConfig config = GameConfig.getInstance();

        config.loadFromFile(configFile.getAbsolutePath());

        assertTrue(configFile.exists());
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        }

        assertEquals(String.valueOf(GameConfig.DEFAULT_GRAVITY), props.getProperty("gravity"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_MOVE_SPEED), props.getProperty("moveSpeed"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_JUMP_IMPULSE), props.getProperty("jumpImpulse"));
    }

    @Test
    void shouldLoadValidPhysicsValuesFromFile(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("config.properties").toFile();
        Files.writeString(configFile.toPath(),
                "gravity=1200.5\n" +
                        "moveSpeed=310.0\n" +
                        "jumpImpulse=620.25\n"
        );

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(1200.5, config.getGravity(), 1e-9);
        assertEquals(310.0, config.getMoveSpeed(), 1e-9);
        assertEquals(620.25, config.getJumpImpulse(), 1e-9);
    }

    @Test
    void shouldIgnoreZeroOrNegativePhysicsValues(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("config.properties").toFile();
        Files.writeString(configFile.toPath(),
                "gravity=0.0\n" +
                        "moveSpeed=-150.0\n" +
                        "jumpImpulse=-400.0\n"
        );

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_GRAVITY, config.getGravity(), 1e-9);
        assertEquals(GameConfig.DEFAULT_MOVE_SPEED, config.getMoveSpeed(), 1e-9);
        assertEquals(GameConfig.DEFAULT_JUMP_IMPULSE, config.getJumpImpulse(), 1e-9);
    }

    @Test
    void shouldThrowIOExceptionForInvalidPhysicsNumberFormat(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("config.properties").toFile();
        Files.writeString(configFile.toPath(), "gravity=non_un_numero\n");

        GameConfig config = GameConfig.getInstance();
        assertThrows(IOException.class, () -> config.loadFromFile(configFile.getAbsolutePath()));
    }
    //US-13: frequenze di caduta dei frammenti di stelle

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
    public void testLoadStarbitSpawnFrequencies(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitMinSpawnFrequency=0.5",
                "starbitMaxSpawnFrequency=4.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(0.5, config.getStarbitMinSpawnFrequency(), 0.001, "La frequenza minima deve corrispondere a quella configurata.");
        assertEquals(4.0, config.getStarbitMaxSpawnFrequency(), 0.001, "La frequenza massima deve corrispondere a quella configurata.");
    }

    @Test
    public void testFrequenciesAreConvertedToIntervals(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitMinSpawnFrequency=0.5",
                "starbitMaxSpawnFrequency=4.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(0.25, config.getStarbitMinSpawnInterval(), 0.001, "L'intervallo minimo deve essere 1 / frequenza massima.");
        assertEquals(2.0, config.getStarbitMaxSpawnInterval(), 0.001, "L'intervallo massimo deve essere 1 / frequenza minima.");
    }

    @Test
    public void testHigherFrequencyMeansShorterIntervals(@TempDir Path tempDir) throws IOException {
        GameConfig config = GameConfig.getInstance();

        config.loadFromFile(writeConfig(tempDir,
                "starbitMinSpawnFrequency=0.5",
                "starbitMaxSpawnFrequency=1.0").getAbsolutePath());
        double slowMaxInterval = config.getStarbitMaxSpawnInterval();

        config.loadFromFile(writeConfig(tempDir,
                "starbitMinSpawnFrequency=2.0",
                "starbitMaxSpawnFrequency=4.0").getAbsolutePath());
        double fastMaxInterval = config.getStarbitMaxSpawnInterval();

        assertTrue(fastMaxInterval < slowMaxInterval, "Aumentando la frequenza i frammenti devono comparire più spesso.");
    }

    @Test
    public void testMissingSpawnFrequenciesFallBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir, "initialHealth=5");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY, config.getStarbitMinSpawnFrequency(), 0.001);
        assertEquals(GameConfig.DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY, config.getStarbitMaxSpawnFrequency(), 0.001);
    }

    @Test
    public void testMinGreaterThanMaxFallsBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitMinSpawnFrequency=5.0",
                "starbitMaxSpawnFrequency=2.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY, config.getStarbitMinSpawnFrequency(), 0.001);
        assertEquals(GameConfig.DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY, config.getStarbitMaxSpawnFrequency(), 0.001);
    }

    @Test
    public void testNonPositiveSpawnFrequencyFallsBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitMinSpawnFrequency=0",
                "starbitMaxSpawnFrequency=3.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY, config.getStarbitMinSpawnFrequency(), 0.001);
        assertEquals(GameConfig.DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY, config.getStarbitMaxSpawnFrequency(), 0.001);
    }

    @Test
    public void testDefaultFileContainsSpawnFrequencies(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("nuovo-config.properties").toFile();

        GameConfig.getInstance().loadFromFile(configFile.getAbsolutePath());

        java.util.Properties props = new java.util.Properties();
        try (java.io.FileInputStream fis = new java.io.FileInputStream(configFile)) {
            props.load(fis);
        }
        assertEquals(String.valueOf(GameConfig.DEFAULT_STARBIT_MIN_SPAWN_FREQUENCY), props.getProperty("starbitMinSpawnFrequency"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_STARBIT_MAX_SPAWN_FREQUENCY), props.getProperty("starbitMaxSpawnFrequency"));
    }

    //US-14: parametri dell'evento "pioggia di frammenti"

    @Test
    public void testLoadStarbitRainParameters(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitRainInterval=30.0",
                "starbitRainDuration=8.0",
                "starbitRainFrequencyMultiplier=2.5");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(30.0, config.getStarbitRainInterval(), 0.001);
        assertEquals(8.0, config.getStarbitRainDuration(), 0.001);
        assertEquals(2.5, config.getStarbitRainFrequencyMultiplier(), 0.001);
    }

    @Test
    public void testInvalidStarbitRainParametersFallBackToDefaults(@TempDir Path tempDir) throws IOException {
        File configFile = writeConfig(tempDir,
                "starbitRainInterval=0",
                "starbitRainDuration=-1.0",
                "starbitRainFrequencyMultiplier=1.0");

        GameConfig config = GameConfig.getInstance();
        config.loadFromFile(configFile.getAbsolutePath());

        assertEquals(GameConfig.DEFAULT_STARBIT_RAIN_INTERVAL, config.getStarbitRainInterval(), 0.001);
        assertEquals(GameConfig.DEFAULT_STARBIT_RAIN_DURATION, config.getStarbitRainDuration(), 0.001);
        assertEquals(GameConfig.DEFAULT_STARBIT_RAIN_FREQUENCY_MULTIPLIER, config.getStarbitRainFrequencyMultiplier(), 0.001);
    }

    @Test
    public void testDefaultFileContainsStarbitRainParameters(@TempDir Path tempDir) throws IOException {
        File configFile = tempDir.resolve("nuovo-config.properties").toFile();

        GameConfig.getInstance().loadFromFile(configFile.getAbsolutePath());

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        }
        assertEquals(String.valueOf(GameConfig.DEFAULT_STARBIT_RAIN_INTERVAL), props.getProperty("starbitRainInterval"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_STARBIT_RAIN_DURATION), props.getProperty("starbitRainDuration"));
        assertEquals(String.valueOf(GameConfig.DEFAULT_STARBIT_RAIN_FREQUENCY_MULTIPLIER), props.getProperty("starbitRainFrequencyMultiplier"));
    }
}
