package model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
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
        return saveFile != null && saveFile.exists() && saveFile.isFile() && saveFile.length() >= 12;
    }

    @Override
    public SaveData loadSave() {
        if (!hasSaveFile()) {
            return null;
        }
        try (DataInputStream in = new DataInputStream(new FileInputStream(saveFile))) {
            int nextLevelIndex = in.readInt();
            int remainingLives = in.readInt();
            int remainingStarbits = in.readInt();
            if (nextLevelIndex < 1 || remainingLives <= 0 || remainingStarbits < 0) {
                return null;
            }
            return new SaveData(nextLevelIndex, remainingLives, remainingStarbits);


        } catch (IOException e) {
            return null;
        }
    }
@Override
public void save(SaveData saveData) throws IOException {
    if (saveData == null) {
        throw new IllegalArgumentException("saveData non può essere null");
    }
    File parent = saveFile.getParentFile();
    if (parent != null) {
        parent.mkdirs();
    }
    try (DataOutputStream out = new DataOutputStream(new FileOutputStream(saveFile))) {
        out.writeInt(saveData.getNextLevelIndex());
        out.writeInt(saveData.getRemainingLives());
        out.writeInt(saveData.getRemainingStarbits());
    }
}

}
