import controller.GameController;
import controller.InputHandler;
import model.*;
import view.*;

import java.io.IOException;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;


import controller.MainMenuController;
import view.MainMenuView;
import view.ScreenNavigator;


public class Main {
    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;
    private static final double GROUND_Y = 600.0;
    private static final double PLAYER_SIZE = 32.0;
    private static final double START_X = 120.0;
    private static final double START_Y = GROUND_Y - PLAYER_SIZE;
    private static final int FRAME_DELAY_MS = 16; // ~60 FPS

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        JFrame frame = new JFrame("CHASING STARS - a sky without a sun");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        MainMenuModel menuModel = new MainMenuModel(new FileSaveRepository());
        MainMenuView menuView = new MainMenuView(menuModel, WINDOW_WIDTH, WINDOW_HEIGHT);
        Set<String> collectedExtraLifeIds = new HashSet<>();
        int[] activeLevelIndex = {1};

        ScreenNavigator navigator = new ScreenNavigator() {

            @Override
            public void restartLevel(int remainingLives) {
                launchLevel(frame, activeLevelIndex[0], remainingLives, GameConfig.getInstance().getInitialStarbits(), this, collectedExtraLifeIds);
            }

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
                collectedExtraLifeIds.clear();
                activeLevelIndex[0] = 1;
                launchLevel(frame, activeLevelIndex[0], GameConfig.getInstance().getInitialLives(), GameConfig.getInstance().getInitialStarbits(), this, collectedExtraLifeIds);
            }

            @Override
            public void startLoadedGame(SaveData saveData) {
                GameConfig config = GameConfig.getInstance();
                int levelIndex = (saveData != null && saveData.getNextLevelIndex() >= 1)
                        ? saveData.getNextLevelIndex()
                        : 1;
                int lives = (saveData != null)
                        ? saveData.getRemainingLives()
                        : config.getInitialLives();
                int starbits = (saveData != null)
                        ? saveData.getRemainingStarbits()
                        : config.getInitialStarbits();
                collectedExtraLifeIds.clear();
                activeLevelIndex[0] = levelIndex;
                launchLevel(frame, levelIndex, lives, starbits, this, collectedExtraLifeIds);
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

    private static void launchLevel(JFrame frame, int initialLives, ScreenNavigator navigator, Set<String> collectedExtraLifeIds) {
        launchLevel(frame, 1, initialLives, GameConfig.getInstance().getInitialStarbits(), navigator, collectedExtraLifeIds);
    }


    private static void launchLevel(JFrame frame, int levelIndex, int initialLives, int initialStarbits, ScreenNavigator navigator, Set<String> collectedExtraLifeIds) {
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
                initialStarbits
        );

        // Create the terrain map
        TerrainMap terrainMap = new TerrainMap();

// Ground segments
        terrainMap.addComponent(new GroundSegment(0.0, GROUND_Y, 1400.0, 120.0));
        terrainMap.addComponent(new GroundSegment(1550.0, GROUND_Y, 1150.0, 120.0));
        terrainMap.addComponent(new GroundSegment(2850.0, GROUND_Y, 1200.0, 120.0));
        terrainMap.addComponent(new GroundSegment(4200.0, GROUND_Y, 1000.0, 120.0));
        terrainMap.addComponent(new GroundSegment(5350.0, GROUND_Y, 1000.0, 120.0));
        terrainMap.addComponent(new GroundSegment(6500.0, GROUND_Y, 500.0, 120.0));

        // Floating platforms
        terrainMap.addComponent(
                new FloatingPlatform(650.0, 470.0, 300.0, 24.0)
        );

        terrainMap.addComponent(
                new FloatingPlatform(1750.0, 440.0, 350.0, 24.0)
        );

        terrainMap.addComponent(
                new FloatingPlatform(2150.0, 330.0, 200.0, 24.0)
        );

        terrainMap.addComponent(
                new FloatingPlatform(4350.0, 450.0, 350.0, 24.0)
        );

        terrainMap.addComponent(
                new FloatingPlatform(5650.0, 460.0, 450.0, 24.0)
        );

// Create the level using the terrain map
        LevelModel model = new LevelModel(
                player,
                terrainMap,
                config.getMoveSpeed(),
                config.getJumpImpulse(),
                config.getGravity()
        );
        model.setCollectedExtraLifeIds(collectedExtraLifeIds);
        model.setCurrentLevelIndex(levelIndex);
        // Per ora esiste un solo livello, quindi è anche l'ultimo (US-26)
        model.setLastLevel(true);
        model.setRequiredStarbits(20);
        double npcWidth = 32.0;
        double npcHeight = 48.0;
        model.setNpc(new Npc(210.0, GROUND_Y - npcHeight, npcWidth, npcHeight, model.getRequiredStarbits()));
        ObstacleCreator plantCreator = new CarnivorousPlantCreator();

        double plantSize = 36.0;
        plantCreator.spawnObstacle(model, 320.0, GROUND_Y - plantSize, plantSize, plantSize );

        ObstacleCreator geyserCreator = new GeyserCreator(2.0, 2.5, true);
        double geyserWidth = 32.0;
        double geyserHeight = 48.0;
        geyserCreator.spawnObstacle(model, 550.0, GROUND_Y - geyserHeight, geyserWidth, geyserHeight);

        ObstacleCreator starbitCreator = new StarbitCreator(-60.0, 140.0, GROUND_Y);
        double starbitSize = 18.0;
        starbitCreator.spawnObstacle(model, 500.0, 40.0, starbitSize, starbitSize);

        configureStarbitFall(model, config, starbitCreator, starbitSize);

        // Create and place fixed collectibles (US-12)
        CollectibleLayout collectibleLayout = new CollectibleLayout();
        collectibleLayout.spawnCollectibles(model);



        GameController controller = new GameController(model, navigator);
        GameView view = new GameView(model, WINDOW_WIDTH, WINDOW_HEIGHT);
        HUDView hudView = new HUDView(model);
        view.setHudView(hudView);

        PauseView pauseView = new PauseView(model);
        pauseView.setController(controller);
        view.setPauseView(pauseView);

        OopsView oopsView = new OopsView(model);
        view.setOopsView(oopsView);

        GameOverView gameOverView = new GameOverView(model);
        view.setGameOverView(gameOverView);

        // Fine livello (US-25): congratulazioni e poi prompt di salvataggio
        view.setLevelCompletedView(new LevelCompletedView(model));
        SavePromptView savePromptView = new SavePromptView(model);
        savePromptView.setController(controller);
        view.setSavePromptView(savePromptView);

        // Fine gioco (US-26): titoli di coda dopo l'ultimo livello
        view.setCreditsView(new CreditsView(model));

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

    /** Prepara la caduta dei frammenti: frequenza variabile (US-13) e pioggia periodica (US-14). */
    private static void configureStarbitFall(LevelModel model, GameConfig config,
                                             ObstacleCreator starbitCreator, double starbitSize) {
        Random random = new Random();

        // frequenze di config.properties (frammenti al secondo), convertite da GameConfig in intervalli
        SpawnIntervalStrategy normalIntervals = new RandomIntervalStrategy(
                config.getStarbitMinSpawnInterval(), config.getStarbitMaxSpawnInterval(), random);
        StarbitSpawner spawner = new StarbitSpawner(
                starbitCreator, normalIntervals, random, starbitSize, 40.0, WINDOW_WIDTH / 2.0);
        model.setStarbitSpawner(spawner);

        // periodicamente la caduta diventa una "pioggia di frammenti", più fitta del normale
        SpawnIntervalStrategy rainIntervals = new RainIntervalStrategy(
                normalIntervals, config.getStarbitRainFrequencyMultiplier());
        model.setStarbitRainEvent(new StarbitRainEvent(
                spawner, normalIntervals, rainIntervals,
                config.getStarbitRainInterval(), config.getStarbitRainDuration()));
    }
}
