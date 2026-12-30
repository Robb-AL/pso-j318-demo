package view;

import controller.GameController;
import model.LevelModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/** Prompt di salvataggio mostrato dopo la schermata di congratulazioni (US-25). */
public class SavePromptView extends OverlayView {
    private static final Color BORDER_ACCENT = new Color(180, 90, 220);
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final Color BUTTON_BG = new Color(42, 34, 78);

    private GameController controller;
    private final JButton saveButton;
    private final JButton dontSaveButton;

    public SavePromptView(LevelModel model) {
        super(model, BORDER_ACCENT);

        saveButton = createPromptButton("Salva");
        dontSaveButton = createPromptButton("Non salvare");

        saveButton.addActionListener(e -> {
            if (controller != null) {
                controller.onSaveClicked();
            }
        });

        dontSaveButton.addActionListener(e -> {
            if (controller != null) {
                controller.onDontSaveClicked();
            }
        });

        cardPanel.add(createLabel("Vuoi salvare la partita?", 24, TITLE_COLOR));
        cardPanel.add(Box.createVerticalStrut(24));
        cardPanel.add(saveButton);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(dontSaveButton);
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean shouldBeVisible(LevelModel model) {
        return model.isSavePrompt();
    }

    private JButton createPromptButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Monospaced", Font.BOLD, 16));
        button.setForeground(TEXT_COLOR);
        button.setBackground(BUTTON_BG);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(240, 42));
        button.setPreferredSize(new Dimension(240, 42));
        button.setBorder(BorderFactory.createLineBorder(BORDER_ACCENT, 1));
        return button;
    }
}
