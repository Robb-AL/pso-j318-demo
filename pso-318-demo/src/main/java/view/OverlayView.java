package view;

import model.GameModelListener;
import model.LevelModel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;

/**
 * Schermata a tutto campo sovrapposta al gioco, con un riquadro al centro (US-25).
 * Le sottoclassi riempiono il riquadro e decidono in quale stato del gioco è visibile (Template Method).
 */
public abstract class OverlayView extends JPanel implements GameModelListener {
    private static final Color OVERLAY_BG = new Color(14, 12, 28, 190);
    private static final Color CARD_BG = new Color(24, 20, 48, 240);

    private final LevelModel model;
    protected final JPanel cardPanel;

    protected OverlayView(LevelModel model, Color borderColor) {
        this.model = model;
        this.model.addListener(this);

        setOpaque(false);
        setLayout(new GridBagLayout());

        cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 2),
                BorderFactory.createEmptyBorder(28, 44, 28, 44)
        ));
        add(cardPanel);
        updateVisibility();
    }

    /** Dice se la schermata va mostrata nello stato attuale del gioco. */
    protected abstract boolean shouldBeVisible(LevelModel model);

    protected JLabel createLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    protected void updateVisibility() {
        setVisible(shouldBeVisible(model));
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        updateVisibility();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(OVERLAY_BG);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
