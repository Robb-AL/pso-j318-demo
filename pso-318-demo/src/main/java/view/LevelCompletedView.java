package view;

import model.GameModelListener;
import model.LevelModel;

import javax.swing.JPanel;

public class LevelCompletedView extends JPanel implements GameModelListener {

    public LevelCompletedView(LevelModel model) {
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        // US-25: da implementare nella fase verde
    }
}
