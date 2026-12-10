package view;

import controller.GameController;
import model.GameModelListener;
import model.LevelModel;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

public class PauseView extends JPanel implements GameModelListener {
    private final LevelModel model;
    private GameController controller;
    private final JButton resumeButton;
    private final JButton mainMenuButton;

    public PauseView(LevelModel model) {
        this.model = model;
        this.model.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        resumeButton = new JButton("Riprendi");
        mainMenuButton = new JButton("Torna al Menu");

        resumeButton.addActionListener(e -> {
            if (controller != null) {
                controller.onResumeClicked();
            }
        });

        mainMenuButton.addActionListener(e -> {
            if (controller != null) {
                controller.onReturnToMenuClicked();
            }
        });

        add(resumeButton);
        add(mainMenuButton);

        setVisible(model.isPaused());
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        setVisible(updatedModel.isPaused());
    }
}
