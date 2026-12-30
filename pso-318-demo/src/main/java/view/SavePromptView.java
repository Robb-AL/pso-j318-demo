package view;

import controller.GameController;
import model.GameModelListener;
import model.LevelModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

/** Prompt di salvataggio mostrato dopo la schermata di congratulazioni (US-25). */
public class SavePromptView extends JPanel implements GameModelListener {
    private static final Color OVERLAY_BG = new Color(14, 12, 28, 190);
    private static final Color CARD_BG = new Color(24, 20, 48, 240);
    private static final Color BORDER_ACCENT = new Color(180, 90, 220);
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final Color BUTTON_BG = new Color(42, 34, 78);

    private final LevelModel model;
    private GameController controller;
    private final JButton saveButton;
    private final JButton dontSaveButton;

    public SavePromptView(LevelModel model) {
        this.model = model;
        this.model.addListener(this);

        setOpaque(false);
        setLayout(new GridBagLayout());

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ACCENT, 2),
                BorderFactory.createEmptyBorder(28, 44, 28, 44)
        ));

        JLabel titleLabel = new JLabel("Vuoi salvare la partita?");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(24));
        cardPanel.add(saveButton);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(dontSaveButton);

        add(cardPanel);
        setVisible(model.isSavePrompt());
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

    public void setController(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        setVisible(updatedModel.isSavePrompt());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setColor(OVERLAY_BG);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        g2d.dispose();
    }
}
