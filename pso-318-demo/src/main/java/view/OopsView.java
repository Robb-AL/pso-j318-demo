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

public class OopsView extends JPanel implements GameModelListener {
    private static final Color OVERLAY_BG = new Color(14, 12, 28, 190);
    private static final Color CARD_BG = new Color(24, 20, 48, 240);
    private static final Color BORDER_ACCENT = new Color(180, 90, 220);
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);

    private final LevelModel model;
    private final JLabel titleLabel;
    private final JLabel livesLabel;

    public OopsView(LevelModel model) {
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

        titleLabel = new JLabel("OPS!");
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 30));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        livesLabel = new JLabel();
        livesLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        livesLabel.setForeground(TEXT_COLOR);
        livesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(12));
        cardPanel.add(livesLabel);

        add(cardPanel);
        updateView();
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        updateView();
        repaint();
    }

    private void updateView() {
        setVisible(model.isOops());
        livesLabel.setText("Vite rimaste: " + model.getPlayer().getLives());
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
