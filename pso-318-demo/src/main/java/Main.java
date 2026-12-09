import controller.GameController;
import controller.InputHandler;

import model.CarnivorousPlantCreator;
import model.GeyserCreator;
import model.LevelModel;
import model.GameConfig;
import model.ObstacleCreator;
import model.Player;
import model.StarFragmentCreator;

import view.GameView;
import view.HUDView;

import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Main {
  private static final int WINDOW_WIDTH = 1280;
  private static final int WINDOW_HEIGHT = 720;
  private static final double GROUND_Y = 600.0;
  private static final double PLAYER_SIZE = 32.0;
  private static final double START_X = 120.0;
  private static final double START_Y = GROUND_Y - PLAYER_SIZE;
  private static final double MOVE_SPEED = 160.0; // px/s
  private static final double JUMP_IMPULSE = 500.0; // px/s
  private static final double GRAVITY = 500.0; // px/s^2
  private static final int FRAME_DELAY_MS = 16; // ~60 FPS

  public static void main(String[] args) {
    SwingUtilities.invokeLater(Main::start);
  }
  
  private static void start() {

    GameConfig config = GameConfig.getInstance();
    try {
      config.loadFromFile("config.properties");
    } catch (IOException e) {
      System.err.println("Avviso: impossibile leggere config.properties, uso valori di default. Dettagli: " + e.getMessage());
    }

    Player player = new Player(
            START_X,
            START_Y,
            PLAYER_SIZE,
            PLAYER_SIZE,
            5,
            config.getInitialHealth(),
            config.getInitialStarbits()
    );
    
    LevelModel model = new LevelModel(player, GROUND_Y, MOVE_SPEED, JUMP_IMPULSE, GRAVITY);
    model.setRequiredStarbits(20);
    ObstacleCreator plantCreator = new CarnivorousPlantCreator();
    double plantSize = 36.0;
    plantCreator.spawnObstacle(model, 320.0, GROUND_Y - plantSize, plantSize, plantSize );

    ObstacleCreator geyserCreator = new GeyserCreator(2.0, 2.5, true);
    double geyserWidth = 32.0;
    double geyserHeight = 48.0;
    geyserCreator.spawnObstacle(model, 550.0, GROUND_Y - geyserHeight, geyserWidth, geyserHeight);

    ObstacleCreator fragmentCreator = new StarFragmentCreator(-60.0, 140.0, GROUND_Y);
    double fragmentSize = 18.0;
    fragmentCreator.spawnObstacle(model, 500.0, 40.0, fragmentSize, fragmentSize);



    GameController controller = new GameController(model);
    GameView view = new GameView(model, WINDOW_WIDTH, WINDOW_HEIGHT);
    HUDView hudView = new HUDView(model);
    view.setHudView(hudView);

    InputHandler inputHandler = new InputHandler(controller);
    view.addKeyListener(inputHandler);

    JFrame frame = new JFrame("Sprint 1 - Greybox Prototype");
    
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setResizable(false);
    frame.add(view);
    frame.pack();

    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
    view.requestFocusInWindow();

    final long[] lastTimeNanos = {System.nanoTime()};

    Timer timer = new Timer(FRAME_DELAY_MS, e -> {
      long now = System.nanoTime();
      double deltaTime = (now - lastTimeNanos[0]) / 1_000_000_000.0;
      lastTimeNanos[0] = now;
// Evita salti enormi se la finestra viene trascinata o messa in pausa
      double clampedDelta = Math.min(deltaTime, 0.05);
      controller.onTick(clampedDelta);
    });
  timer.start();

}

}
