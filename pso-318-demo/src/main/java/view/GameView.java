package view;

import model.GameModelListener;
import model.LevelModel;
import model.Player;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import model.CarnivorousPlant;
import model.Obstacle;
import java.awt.BorderLayout;
import model.Geyser;
import model.Starbit;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import model.TerrainMap;
import model.TerrainSurface;
import model.GroundSegment;
import model.FloatingPlatform;




public class GameView extends JPanel implements GameModelListener {
    private final LevelModel model;
    private BufferedImage background;
    private final TutorialView tutorialView;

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
        this.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 12));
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
        drawPlayer(g2d);

        g2d.dispose();
        // Disegno del tutorial in coordinate dello schermo
        Graphics2D tutorialGraphics = (Graphics2D) g.create();

        tutorialView.draw(tutorialGraphics);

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

    private void drawPlayer(Graphics2D g2d) {
        Player player = model.getPlayer();
        int px = (int) Math.round(player.getX());
        int py = (int) Math.round(player.getY());
        int pw = (int) Math.round(player.getWidth());
        int ph = (int) Math.round(player.getHeight());

        g2d.setColor(new Color(38, 120, 210));
        g2d.fillRect(px, py, pw, ph);

        g2d.setColor(new Color(20, 68, 125));
        g2d.drawRect(px, py, pw, ph);

    }
    @Override
    public void doLayout() {
        super.doLayout();
        for (java.awt.Component comp : getComponents()) {
            if (comp instanceof PauseView) {
                comp.setBounds(0, 0, getWidth(), getHeight());
            }
        }
    }

}
