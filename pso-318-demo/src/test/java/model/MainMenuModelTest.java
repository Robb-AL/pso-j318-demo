package model;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MainMenuModelTest {

    @Test
    void shouldReportSaveAvailableWhenRepositoryHasSaveFile() {
        SaveRepository repositoryWithSave = new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return true;
            }

            @Override
            public SaveData loadSave() {
                return new SaveData(2, 4);
            }

            @Override
            public void save(SaveData saveData) {
            }
        };

        MainMenuModel menuModel = new MainMenuModel(repositoryWithSave);

        assertTrue(menuModel.isSaveAvailable());
    }

    @Test
    void shouldReportNoSaveAvailableWhenRepositoryHasNoSaveFile() {
        SaveRepository emptyRepository = new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return false;
            }

            @Override
            public SaveData loadSave() {
                return null;
            }

            @Override
            public void save(SaveData saveData) {
            }
        };

        MainMenuModel menuModel = new MainMenuModel(emptyRepository);

        assertFalse(menuModel.isSaveAvailable());
    }

    @Test
    void shouldLoadSaveDataWhenSaveIsAvailable() {
        SaveData expectedSave = new SaveData(3, 2);
        SaveRepository repositoryWithSave = new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return true;
            }

            @Override
            public SaveData loadSave() {
                return expectedSave;
            }

            @Override
            public void save(SaveData saveData) {
            }
        };

        MainMenuModel menuModel = new MainMenuModel(repositoryWithSave);
        SaveData loaded = menuModel.loadSavedGame();

        assertNotNull(loaded);
        assertEquals(3, loaded.getNextLevelIndex());
        assertEquals(2, loaded.getRemainingLives());
    }

    @Test
    void shouldNotifyListenersWhenRefreshingSaveAvailability() {
        SaveRepository repository = new SaveRepository() {
            @Override
            public boolean hasSaveFile() {
                return true;
            }

            @Override
            public SaveData loadSave() {
                return new SaveData(1, 5);
            }

            @Override
            public void save(SaveData saveData) {
            }
        };

        MainMenuModel menuModel = new MainMenuModel(repository);
        AtomicInteger notifications = new AtomicInteger(0);
        menuModel.addListener(model -> notifications.incrementAndGet());

        menuModel.refreshSaveAvailability();

        assertEquals(1, notifications.get());
    }
}