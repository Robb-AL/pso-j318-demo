
package view;

import model.GameModelListener;
import model.LevelModel;
import model.Player;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class HUDView extends JPanel implements GameModelListener {
    // test rosso: fallimento, codice ancora non implementato
    private final LevelModel model;

    private final JLabel healthLabel;
    private final JLabel livesLabel;
    private final JLabel starbitsLabel;
    private final JLabel requiredStarbitsLabel;

    private static final Color PINK = new Color(255, 65, 170);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final Color EMPTY_HEART = new Color(100, 65, 100);

    public HUDView(LevelModel model) {

        this.model = model;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        Font pixelFont = new Font("Monospaced", Font.BOLD, 16);

        healthLabel = new JLabel();
        livesLabel = new JLabel();
        starbitsLabel = new JLabel();
        requiredStarbitsLabel = new JLabel();

        JLabel[] labels = {
                healthLabel,
                livesLabel,
                starbitsLabel,
                requiredStarbitsLabel
        };

        for (JLabel label : labels) {
            label.setFont(pixelFont);
            label.setForeground(TEXT_COLOR);
            label.setAlignmentX(LEFT_ALIGNMENT);
            add(label);
        }

        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        model.addListener(this);

        updateCounters();
    }

    private void updateCounters() {

        Player player = model.getPlayer();

        int health = Math.max(0, Math.min(4, player.getHealth()));

        StringBuilder hearts = new StringBuilder("<html>SALUTE&nbsp;&nbsp;");

        for (int i = 0; i < 4; i++) {

            if (i < health) {
                hearts.append("<font color='#FF41AA'>♥</font> ");
            } else {
                hearts.append("<font color='#644164'>♥</font> ");
            }
        }

        hearts.append("</html>");

        healthLabel.setText(hearts.toString());

        livesLabel.setText("VITE  x" + player.getLives());

        starbitsLabel.setText(
                "FRAMMENTI  ◆ " + player.getStarbits()
        );

        requiredStarbitsLabel.setText(
                "NECESSARI  ◆ " + model.getRequiredStarbits()
        );

        repaint();
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        updateCounters();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();

        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF
        );

        g2d.setColor(new Color(18, 16, 36, 225));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(new Color(180, 90, 220));
        g2d.drawRect(0, 0, getWidth() - 1, getHeight() - 1);

        g2d.dispose();
    }
}
