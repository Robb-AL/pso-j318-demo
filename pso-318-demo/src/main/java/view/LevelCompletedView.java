package view;

import model.GameModelListener;
import model.LevelModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

/** Schermata di congratulazioni mostrata al completamento del livello (US-25). */
public class LevelCompletedView extends JPanel implements GameModelListener {
    private static final Color OVERLAY_BG = new Color(14, 12, 28, 190);
    private static final Color CARD_BG = new Color(24, 20, 48, 240);
    private static final Color BORDER_ACCENT = new Color(80, 240, 180);
    private static final Color TITLE_COLOR = new Color(80, 240, 180);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);

    private final LevelModel model;

    public LevelCompletedView(LevelModel model) {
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

        JLabel titleLabel = new JLabel("CONGRATULAZIONI!");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 30));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Livello completato");
        subtitleLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        subtitleLabel.setForeground(TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(12));
        cardPanel.add(subtitleLabel);

        add(cardPanel);
        setVisible(model.isLevelCompleted());
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        setVisible(updatedModel.isLevelCompleted());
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
