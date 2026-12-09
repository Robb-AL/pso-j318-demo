package model;

public interface SaveRepository {
    boolean hasSaveFile();
    SaveData loadSave();
}
