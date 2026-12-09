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
}
