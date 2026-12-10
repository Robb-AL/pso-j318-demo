package model;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class FileSaveRepository implements SaveRepository {
    private final File saveFile;

    public FileSaveRepository() {
        this(new File("savegame.dat"));
    }

    public FileSaveRepository(File saveFile) {
        this.saveFile = saveFile;
    }

    @Override
    public boolean hasSaveFile() {
        return saveFile != null && saveFile.exists() && saveFile.isFile() && saveFile.length() >= 8;
    }

    @Override
    public SaveData loadSave() {
        if (!hasSaveFile()) {
            return null;
        }
        try (DataInputStream in = new DataInputStream(new FileInputStream(saveFile))) {
            int nextLevelIndex = in.readInt();
            int remainingLives = in.readInt();
            if (nextLevelIndex < 1 || remainingLives <= 0) {
                return null;
            }
            return new SaveData(nextLevelIndex, remainingLives);
        } catch (IOException e) {
            return null;
        }
    }
}
