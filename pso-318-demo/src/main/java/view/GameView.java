package view;

import model.GameModelListener;
import model.LevelModel;
import model.Player;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import model.CarnivorousPlant;
import model.Obstacle;
import java.awt.BorderLayout;
import model.Geyser;
import model.Collectible;
import model.ExtraLife;
import model.HealthPoint;
import model.Starbit;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import model.TerrainMap;
import model.TerrainSurface;
import model.GroundSegment;
import model.FloatingPlatform;
import model.Npc;
import model.ShipComponent;





public class GameView extends JPanel implements GameModelListener {
    private final LevelModel model;
    private BufferedImage background;
    private final TutorialView tutorialView;
    private HUDView hudView;


    public GameView(LevelModel model, int width, int height) {
        this.model = model;
        this.model.addListener(this);
        this.tutorialView = new TutorialView();

        setPreferredSize(new Dimension(width, height));
        setBackground(new Color(242, 244, 248));
        setFocusable(true);

        // Caricamento dell'immagine di sfondo
        try {
            background = ImageIO.read(
                    getClass().getResource("/images/background2.png")
            );
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Errore nel caricamento dello sfondo");
            e.printStackTrace();
        }
    }
    public void setHudView(HUDView hudView) {
        this.hudView = hudView;
        this.setLayout(null);
        java.awt.Dimension hudSize = hudView.getPreferredSize();
        hudView.setBounds(12, 12, hudSize.width, hudSize.height);
        this.add(hudView);
        this.revalidate();
        this.repaint();
    }
    public void setPauseView(PauseView pauseView) {
        pauseView.setBounds(0, 0, getPreferredSize().width, getPreferredSize().height);
        this.add(pauseView);
        this.setComponentZOrder(pauseView, 0);
        this.revalidate();
        this.repaint();
    }
    public void setOopsView(OopsView oopsView) {
        oopsView.setBounds(0, 0, getPreferredSize().width, getPreferredSize().height);
        this.add(oopsView);
        this.setComponentZOrder(oopsView, 0);
        this.revalidate();
        this.repaint();
    }

    public void setGameOverView(GameOverView gameOverView) {
        gameOverView.setBounds(0, 0, getPreferredSize().width, getPreferredSize().height);
        this.add(gameOverView);
        this.setComponentZOrder(gameOverView, 0);
        this.revalidate();
        this.repaint();
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        repaint();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);


        Graphics2D g2d = (Graphics2D) g.create();
        int cameraX = (int) (model.getPlayer().getX() + model.getPlayer().getWidth() / 2.0 - getWidth() / 2.0);

        cameraX = Math.max(0, Math.min(model.getWorldWidth() - getWidth(), cameraX));

        g2d.translate(-cameraX, 0);
        // Disegno dello sfondo
        if (background != null) {
            g2d.drawImage(background, 0, 0, this);
        }
        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        drawGround(g2d);
        drawObstacles(g2d);
        drawCollectibles(g2d);
        drawNpc(g2d);
        drawPlayer(g2d);

        g2d.dispose();
        // Disegno del tutorial in coordinate dello schermo
        Graphics2D tutorialGraphics = (Graphics2D) g.create();

        tutorialView.draw(tutorialGraphics);

        if (model.isLevelCompleted()) {
            drawLevelCompletedBanner(tutorialGraphics);
        }

        tutorialGraphics.dispose();
    }

    private void drawGround(Graphics2D g2d) {
        TerrainMap terrainMap = model.getTerrainMap();

        // Draw the old ground if no terrain map is available
        if (terrainMap == null) {
            int groundY = (int) Math.round(model.getGroundY());
            int panelHeight = getHeight();
            int groundHeight = Math.max(0, panelHeight - groundY);

            g2d.setColor(new Color(90, 100, 115));
            g2d.fillRect(0, groundY, model.getWorldWidth(), groundHeight);

            g2d.setColor(new Color(55, 62, 72));
            g2d.drawLine(0, groundY, model.getWorldWidth(), groundY);

            return;
        }

        // Draw each terrain surface separately
        for (TerrainSurface surface : terrainMap.getSurfaces()) {
            int x = (int) Math.round(surface.getX());
            int y = (int) Math.round(surface.getY());
            int width = (int) Math.round(surface.getWidth());
            int height = (int) Math.round(surface.getHeight());

            if (surface instanceof GroundSegment) {
                g2d.setColor(new Color(90, 100, 115));
                g2d.fillRect(x, y, width, height);

                g2d.setColor(new Color(55, 62, 72));
                g2d.drawLine(x, y, x + width, y);

            } else if (surface instanceof FloatingPlatform) {
                g2d.setColor(new Color(110, 125, 145));
                g2d.fillRect(x, y, width, height);

                g2d.setColor(new Color(75, 85, 105));
                g2d.drawLine(x, y, x + width, y);
            }
        }
    }

    private void drawObstacles(Graphics2D g2d) {
        for (Obstacle obstacle : model.getObstacles()) {
            if (obstacle instanceof CarnivorousPlant){
                int ox = (int) Math.round(obstacle.getX());
                int oy = (int) Math.round(obstacle.getY());
                int ow = (int) Math.round(obstacle.getWidth());
                int oh = (int) Math.round(obstacle.getHeight());

                g2d.setColor(new Color(46,175,80));
                g2d.fillRect(ox, oy, ow, oh);

                g2d.setColor(new Color(24, 105, 45));
                g2d.drawRect(ox, oy, ow, oh);
            } else if (obstacle instanceof Geyser geyser){
                int ox = (int) Math.round(obstacle.getX());
                int oy = (int) Math.round(obstacle.getY());
                int ow = (int) Math.round(obstacle.getWidth());
                int oh = (int) Math.round(obstacle.getHeight());

                g2d.setColor(geyser.isActive() ? new Color(230, 80, 40) : new Color(140, 145, 155));
                g2d.fillRect(ox, oy, ow, oh);

                g2d.setColor(new Color(60, 40, 40));
                g2d.drawRect(ox, oy, ow, oh);
            } else if (obstacle instanceof Starbit starbit) {
                int ox = (int) Math.round(obstacle.getX());
                int oy = (int) Math.round(obstacle.getY());
                int ow = (int) Math.round(obstacle.getWidth());
                int oh = (int) Math.round(obstacle.getHeight());

                // US-15: giallo in caduta (fa danno), azzurro a terra (collezionabile)
                boolean collectible = starbit.isCollectible();
                g2d.setColor(collectible ? new Color(120, 220, 255) : new Color(255, 210, 50));
                g2d.fillRect(ox, oy, ow, oh);

                g2d.setColor(collectible ? new Color(30, 120, 180) : new Color(180, 130, 10));
                g2d.drawRect(ox, oy, ow, oh);
            }
        }
    }

    private void drawCollectibles(Graphics2D g2d) {
        for (Collectible collectible : model.getCollectibles()) {
            if (collectible instanceof ExtraLife) {
                int cx = (int) Math.round(collectible.getX());
                int cy = (int) Math.round(collectible.getY());
                int cw = (int) Math.round(collectible.getWidth());
                int ch = (int) Math.round(collectible.getHeight());

                g2d.setColor(new Color(66, 220, 200));
                g2d.fillOval(cx, cy, cw, ch);

                g2d.setColor(new Color(197, 255, 245));
                g2d.drawOval(cx, cy, cw, ch);
            } else if (collectible instanceof HealthPoint) {
                int cx = (int) Math.round(collectible.getX());
                int cy = (int) Math.round(collectible.getY());
                int cw = (int) Math.round(collectible.getWidth());
                int ch = (int) Math.round(collectible.getHeight());

                // Health point: same pink as the HUD hearts
                g2d.setColor(new Color(255, 65, 170));
                g2d.fillOval(cx, cy, cw, ch);

                g2d.setColor(new Color(255, 220, 235));
                g2d.drawOval(cx, cy, cw, ch);
            } else if (collectible instanceof ShipComponent) {
                int cx = (int) Math.round(collectible.getX());
                int cy = (int) Math.round(collectible.getY());
                int cw = (int) Math.round(collectible.getWidth());
                int ch = (int) Math.round(collectible.getHeight());

                g2d.setColor(new Color(80, 240, 180));
                g2d.fillRect(cx, cy, cw, ch);

                g2d.setColor(new Color(240, 255, 250));
                g2d.drawRect(cx, cy, cw, ch);

            }
        }
    }
    private void drawNpc(Graphics2D g2d) {
        Npc npc = model.getNpc();
        if (npc == null) {
            return;
        }

        int nx = (int) Math.round(npc.getX());
        int ny = (int) Math.round(npc.getY());
        int nw = (int) Math.round(npc.getWidth());
        int nh = (int) Math.round(npc.getHeight());

        // Corpo e contorno dell'NPC nativo
        g2d.setColor(new Color(155, 70, 200));
        g2d.fillRect(nx, ny, nw, nh);
        g2d.setColor(new Color(240, 225, 255));
        g2d.drawRect(nx, ny, nw, nh);

        // Occhi luminosi ad alto contrasto
        g2d.setColor(new Color(255, 210, 50));
        g2d.fillRect(nx + 7, ny + 10, 5, 5);
        g2d.fillRect(nx + nw - 12, ny + 10, 5, 5);

        // Fumetto di dialogo sopra l'NPC
        String dialogue = npc.getDialogue();
        Font dialogueFont = new Font("Monospaced", Font.BOLD, 13);
        g2d.setFont(dialogueFont);
        FontMetrics fm = g2d.getFontMetrics();

        int paddingX = 12;
        int bubbleWidth = fm.stringWidth(dialogue) + paddingX * 2;
        int bubbleHeight = 30;
        int bubbleX = Math.max(10, nx + (nw / 2) - (bubbleWidth / 2));
        int bubbleY = ny - bubbleHeight - 12;

        g2d.setColor(new Color(18, 16, 36, 230));
        g2d.fillRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight);

        g2d.setColor(new Color(180, 90, 220));
        g2d.drawRect(bubbleX, bubbleY, bubbleWidth, bubbleHeight);

        g2d.setColor(new Color(240, 225, 255));
        g2d.drawString(dialogue, bubbleX + paddingX, bubbleY + 20);
    }


    private void drawPlayer(Graphics2D g2d) {
        Player player = model.getPlayer();
        int px = (int) Math.round(player.getX());
        int py = (int) Math.round(player.getY());
        int pw = (int) Math.round(player.getWidth());
        int ph = (int) Math.round(player.getHeight());

        Color fillColor = new Color(38, 120, 210);
        Color borderColor = new Color(20, 68, 125);

        if (player.isInvulnerable()) {
            // Frequenza di pulsazione (più alto = pulsa più velocemente)
            double frequency = 12.0;
            double t = System.currentTimeMillis() / 1000.0;
            // Normalizza Math.sin da [-1, 1] a [0, 1]
            double pulse = (Math.sin(t * frequency) + 1.0) / 2.0;

            fillColor = blendColors(fillColor, new Color(220, 50, 50), pulse);
            borderColor = blendColors(borderColor, new Color(130, 20, 20), pulse);
        }

        g2d.setColor(fillColor);
        g2d.fillRect(px, py, pw, ph);

        g2d.setColor(borderColor);
        g2d.drawRect(px, py, pw, ph);
    }

    private Color blendColors(Color from, Color to, double ratio) {
        int r = (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * ratio);
        int g = (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * ratio);
        int b = (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * ratio);
        return new Color(r, g, b);
    }

    private void drawLevelCompletedBanner(Graphics2D g2d) {
        int boxWidth = 460;
        int boxHeight = 96;
        int boxX = (getWidth() - boxWidth) / 2;
        int boxY = (getHeight() - boxHeight) / 2;

        g2d.setColor(new Color(18, 16, 36, 235));
        g2d.fillRect(boxX, boxY, boxWidth, boxHeight);

        g2d.setColor(new Color(80, 240, 180));
        g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 24));
        g2d.setColor(new Color(80, 240, 180));
        g2d.drawString("LIVELLO COMPLETATO!", boxX + 95, boxY + 42);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2d.setColor(new Color(240, 225, 255));
        g2d.drawString("Componente dell'astronave recuperato", boxX + 75, boxY + 72);
    }

    @Override
    public void doLayout() {
        super.doLayout();
        if (hudView != null) {
            java.awt.Dimension hudSize = hudView.getPreferredSize();
            hudView.setBounds(12, 12, hudSize.width, hudSize.height);
        }
        for (java.awt.Component comp : getComponents()) {
            if (comp instanceof PauseView || comp instanceof OopsView || comp instanceof GameOverView) {
                comp.setBounds(0, 0, getWidth(), getHeight());
            }
        }
    }

}
