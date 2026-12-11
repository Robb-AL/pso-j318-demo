import controller.GameController;
import controller.InputHandler;

import model.CarnivorousPlantCreator;
import model.GeyserCreator;
import model.LevelModel;
import model.GameConfig;
import model.ObstacleCreator;
import model.Player;
import model.RandomIntervalStrategy;
import model.SpawnIntervalStrategy;
import model.StarFragmentCreator;
import model.StarFragmentSpawner;

import view.GameView;
import view.HUDView;
import view.PauseView;

import java.io.IOException;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;


import controller.MainMenuController;
import model.FileSaveRepository;
import model.MainMenuModel;
import model.SaveData;
import view.MainMenuView;
import view.ScreenNavigator;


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
    JFrame frame = new JFrame("PSO J318.5-22 - Avventura nello Spazio");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setResizable(false);

    MainMenuModel menuModel = new MainMenuModel(new FileSaveRepository());
    MainMenuView menuView = new MainMenuView(menuModel, WINDOW_WIDTH, WINDOW_HEIGHT);

    ScreenNavigator navigator = new ScreenNavigator() {
      @Override
      public void showMainMenu() {
        frame.getContentPane().removeAll();
        menuModel.refreshSaveAvailability();
        frame.add(menuView);
        frame.revalidate();
        frame.repaint();
      }

      @Override
      public void startNewGame() {
        launchLevel(frame, 5, this);
      }

      @Override
      public void startLoadedGame(SaveData saveData) {
        int lives = (saveData != null) ? saveData.getRemainingLives() : 5;
        launchLevel(frame, lives, this);
      }

      @Override
      public void exitApplication() {
        frame.dispose();
        System.exit(0);
      }
    };

    MainMenuController menuController = new MainMenuController(menuModel, navigator);
    menuView.setController(menuController);

    frame.add(menuView);
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

    private static void launchLevel(JFrame frame, int initialLives, ScreenNavigator navigator) {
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
            initialLives,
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

    // i frammenti continuano a cadere a intervalli variabili, entro i limiti di config.properties

     Random random = new Random();
     SpawnIntervalStrategy fragmentIntervals = new RandomIntervalStrategy(
              config.getStarFragmentMinSpawnInterval(),
              config.getStarFragmentMaxSpawnInterval(),
              random );

     model.setStarFragmentSpawner(new StarFragmentSpawner(
             fragmentCreator, fragmentIntervals, random, fragmentSize, 40.0, WINDOW_WIDTH / 2.0));



        GameController controller = new GameController(model, navigator);
        GameView view = new GameView(model, WINDOW_WIDTH, WINDOW_HEIGHT);
        HUDView hudView = new HUDView(model);
        view.setHudView(hudView);

        PauseView pauseView = new PauseView(model);
        pauseView.setController(controller);
        view.setPauseView(pauseView);
        model.addListener(updated -> {
            if (!updated.isPaused()) {
                view.requestFocusInWindow();
            }
        });

    InputHandler inputHandler = new InputHandler(controller);
    view.addKeyListener(inputHandler);

    frame.getContentPane().removeAll();
    frame.add(view);
    frame.revalidate();
    frame.repaint();
    view.requestFocusInWindow();

    final long[] lastTimeNanos = {System.nanoTime()};

    Timer timer = new Timer(FRAME_DELAY_MS, e -> {
        if (!view.isDisplayable()) {
            ((Timer) e.getSource()).stop();
            return;
        }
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
