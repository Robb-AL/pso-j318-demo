package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** US-28: salvataggio e caricamento di livello successivo, vite residue e frammenti residui. */
class SaveFileManagementTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldStoreAndExposeNextLevelIndexRemainingLivesAndRemainingStarbitsInSaveData() {
        SaveData data = new SaveData(2, 4, 15);

        assertEquals(2, data.getNextLevelIndex());
        assertEquals(4, data.getRemainingLives());
        assertEquals(15, data.getRemainingStarbits());
    }

    @Test
    void shouldDefaultRemainingStarbitsToZeroInTwoArgumentConstructor() {
        SaveData data = new SaveData(2, 4);

        assertEquals(2, data.getNextLevelIndex());
        assertEquals(4, data.getRemainingLives());
        assertEquals(0, data.getRemainingStarbits());
    }

    @Test
    void shouldSaveAndLoadNextLevelIndexLivesAndStarbitsInFileSaveRepository() throws IOException {
        java.io.File saveFile = tempDir.resolve("savegame.dat").toFile();
        FileSaveRepository repository = new FileSaveRepository(saveFile);
        SaveData toSave = new SaveData(2, 3, 18);

        repository.save(toSave);

        assertTrue(repository.hasSaveFile());
        SaveData loaded = repository.loadSave();
        assertNotNull(loaded);
        assertEquals(2, loaded.getNextLevelIndex());
        assertEquals(3, loaded.getRemainingLives());
        assertEquals(18, loaded.getRemainingStarbits());
    }

    @Test
    void shouldCreateSaveDataFromLevelModelWithNextLevelIndexAndResidualResources() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 4, 4, 12);
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        model.setCurrentLevelIndex(1);

        SaveData snapshot = model.createSaveData();

        assertEquals(2, snapshot.getNextLevelIndex());
        assertEquals(4, snapshot.getRemainingLives());
        assertEquals(12, snapshot.getRemainingStarbits());
    }
}

