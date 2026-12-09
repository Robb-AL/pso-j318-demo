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
import model.StarFragment;




public class GameView extends JPanel implements GameModelListener {
    private final LevelModel model;
    public GameView(LevelModel model, int width, int height) {
        this.model = model;
        this.model.addListener(this);

        setPreferredSize(new Dimension(width, height));
        setBackground(new Color(242, 244, 248));
        setFocusable(true);
    }
    public void setHudView(HUDView hudView) {
        this.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 12));
        this.add(hudView);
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
        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        drawGround(g2d);
        drawObstacles(g2d);
        drawPlayer(g2d);

        g2d.dispose();
    }
        
    private void drawGround(Graphics2D g2d) {
        int groundY = (int) Math.round(model.getGroundY());
        int panelHeight = getHeight();
        int groundHeight = Math.max(0, panelHeight - groundY);
        
        g2d.setColor(new Color(90, 100, 115));
        g2d.fillRect(0, groundY, getWidth(), groundHeight);
    
        g2d.setColor(new Color(55, 62, 72));
        g2d.drawLine(0, groundY, getWidth(), groundY);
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
            } else if (obstacle instanceof StarFragment) {
                int ox = (int) Math.round(obstacle.getX());
                int oy = (int) Math.round(obstacle.getY());
                int ow = (int) Math.round(obstacle.getWidth());
                int oh = (int) Math.round(obstacle.getHeight());

                g2d.setColor(new Color(255, 210, 50));
                g2d.fillRect(ox, oy, ow, oh);

                g2d.setColor(new Color(180, 130, 10));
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


}
