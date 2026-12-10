package controller;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class InputHandler extends KeyAdapter{
    private final GameController controller;

    public InputHandler (GameController controller) {
        this.controller = controller;
    }

    @Override
    public void keyPressed (KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> controller.onLeftPressed();
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> controller.onRightPressed();
            case KeyEvent.VK_SPACE, KeyEvent.VK_W, KeyEvent.VK_UP -> controller.onJumpPressed();
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_P -> controller.onPausePressed();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> controller.onLeftReleased();
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> controller.onRightReleased();
        }
    }
}
