package model;

import java.io.IOException;

public interface SaveRepository {
    boolean hasSaveFile();
    SaveData loadSave();

    void save(SaveData saveData) throws IOException;
}
