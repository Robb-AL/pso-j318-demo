package view;

import controller.MainMenuController;
import model.MainMenuModel;
import model.MenuModelListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Dimension;

public class MainMenuView extends JPanel implements MenuModelListener {
    private final MainMenuModel model;
    private MainMenuController controller;

    private final JButton newGameButton;
    private final JButton loadGameButton;
    private final JButton exitButton;

    public MainMenuView(MainMenuModel model, int width, int height) {
        this.model = model;
        this.model.addListener(this);

        setPreferredSize(new Dimension(width, height));

        newGameButton = new JButton("Nuova Partita");
        loadGameButton = new JButton("Carica Partita");
        exitButton = new JButton("Chiudi Applicazione");

        newGameButton.addActionListener(e -> {
            if (controller != null) {
                controller.onNewGameClicked();
            }
        });

        loadGameButton.addActionListener(e -> {
            if (controller != null) {
                controller.onLoadGameClicked();
            }
        });

        exitButton.addActionListener(e -> {
            if (controller != null) {
                controller.onExitClicked();
            }
        });

        add(newGameButton);
        add(loadGameButton);
        add(exitButton);

        updateLoadButtonState();
    }

    public void setController(MainMenuController controller) {
        this.controller = controller;
    }

    @Override
    public void onMenuModelUpdated(MainMenuModel updatedModel) {
        updateLoadButtonState();
    }

    private void updateLoadButtonState() {
        loadGameButton.setEnabled(model.isSaveAvailable());
    }
}
