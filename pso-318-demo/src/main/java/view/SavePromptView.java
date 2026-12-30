package view;

import controller.GameController;
import model.GameModelListener;
import model.LevelModel;

import javax.swing.JPanel;

public class SavePromptView extends JPanel implements GameModelListener {

    public SavePromptView(LevelModel model) {
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        // US-25: da implementare nella fase verde
    }

    public void setController(GameController controller) {
    }
}
