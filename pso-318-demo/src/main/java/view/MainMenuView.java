package view;

import controller.MainMenuController;
import model.MainMenuModel;
import model.MenuModelListener;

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

public class MainMenuView extends JPanel implements MenuModelListener {
    private static final Color BG_SPACE = new Color(14, 12, 28);
    private static final Color PANEL_BG = new Color(24, 20, 48, 235);
    private static final Color BORDER_ACCENT = new Color(180, 90, 220);
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color SUBTITLE_COLOR = new Color(240, 225, 255);
    private static final Color BUTTON_BG = new Color(42, 34, 78);
    private static final Color BUTTON_DISABLED_FG = new Color(130, 120, 150);

    private final MainMenuModel model;
    private MainMenuController controller;

    private final JButton newGameButton;
    private final JButton loadGameButton;
    private final JButton exitButton;

    public MainMenuView(MainMenuModel model, int width, int height) {
        this.model = model;
        this.model.addListener(this);

        setPreferredSize(new Dimension(width, height));
        setBackground(BG_SPACE);
        setLayout(new GridBagLayout());

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ACCENT, 2),
                BorderFactory.createEmptyBorder(32, 48, 32, 48)
        ));

        JLabel titleLabel = new JLabel("PSO J318.5-22");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 34));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("AVVENTURA NELLO SPAZIO");
        subtitleLabel.setFont(new Font("Monospaced", Font.BOLD, 15));
        subtitleLabel.setForeground(SUBTITLE_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        newGameButton = createMenuButton("Nuova Partita");
        loadGameButton = createMenuButton("Carica Partita");
        exitButton = createMenuButton("Chiudi Applicazione");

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

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(subtitleLabel);
        cardPanel.add(Box.createVerticalStrut(32));
        cardPanel.add(newGameButton);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(loadGameButton);
        cardPanel.add(Box.createVerticalStrut(14));
        cardPanel.add(exitButton);

        add(cardPanel);
        updateLoadButtonState();
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Monospaced", Font.BOLD, 16));
        button.setForeground(SUBTITLE_COLOR);
        button.setBackground(BUTTON_BG);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(260, 44));
        button.setPreferredSize(new Dimension(260, 44));
        button.setBorder(BorderFactory.createLineBorder(BORDER_ACCENT, 1));
        return button;
    }

    public void setController(MainMenuController controller) {
        this.controller = controller;
    }

    @Override
    public void onMenuModelUpdated(MainMenuModel updatedModel) {
        updateLoadButtonState();
    }

    private void updateLoadButtonState() {
        boolean enabled = model.isSaveAvailable();
        loadGameButton.setEnabled(enabled);
        loadGameButton.setForeground(enabled ? SUBTITLE_COLOR : BUTTON_DISABLED_FG);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        g2d.setColor(new Color(220, 210, 255, 160));
        for (int i = 0; i < 65; i++) {
            int sx = (i * 197) % Math.max(1, getWidth());
            int sy = (i * 113) % Math.max(1, getHeight());
            int size = (i % 3 == 0) ? 3 : 2;
            g2d.fillRect(sx, sy, size, size);
        }
        g2d.dispose();
    }
}