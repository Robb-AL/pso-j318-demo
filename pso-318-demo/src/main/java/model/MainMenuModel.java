package model;

import java.util.ArrayList;
import java.util.List;

public class MainMenuModel {
    private final SaveRepository saveRepository;
    private boolean saveAvailable;
    private final List<MenuModelListener> listeners = new ArrayList<>();

    public MainMenuModel(SaveRepository saveRepository) {
        this.saveRepository = saveRepository;
        this.saveAvailable = saveRepository != null && saveRepository.hasSaveFile();
    }

    public void refreshSaveAvailability() {
        this.saveAvailable = saveRepository != null && saveRepository.hasSaveFile();
        notifyListeners();
    }

    public boolean isSaveAvailable() {
        return saveAvailable;
    }

    public SaveData loadSavedGame() {
        if (!saveAvailable || saveRepository == null) {
            return null;
        }
        return saveRepository.loadSave();
    }

    public void addListener(MenuModelListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(MenuModelListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (MenuModelListener listener : new ArrayList<>(listeners)) {
            listener.onMenuModelUpdated(this);
        }
    }
}