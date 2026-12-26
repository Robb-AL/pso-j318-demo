package controller;

import model.AirborneState;
import model.GroundedState;
import model.LevelModel;
import model.Player;
import model.SaveData;
import view.ScreenNavigator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

    private static final double DELTA = 1e-6;

    private Player player;
    private LevelModel model;
    private GameController controller;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        controller = new GameController(model);
    }

    @Test
    void shouldMoveRightOnTickWhenRightPressedAndStopOnRelease() {
        controller.onRightPressed();
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);

        controller.onRightReleased();
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);
    }

    @Test
    void shouldMoveLeftOnTickWhenLeftPressed() {
        controller.onLeftPressed();
        controller.onTick(0.25);

        assertEquals(50.0, player.getX(), DELTA);
    }

    @Test
    void shouldTriggerJumpAndAdvancePhysicsOnTick() {
        controller.onJumpPressed();

        assertInstanceOf(AirborneState.class, player.getVerticalState());

        controller.onTick(0.1);
        assertTrue(player.getY() < 368.0);

        for (int i = 0; i < 20; i++) {
            controller.onTick(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(368.0, player.getY(), DELTA);
    }
    @Test
    void pauseIsIgnoredDuringOopsState() {
        player.takeFatalDamage();
        controller.onTick(0.016);
        assertTrue(model.isOops());

        controller.onPausePressed();

        assertFalse(model.isPaused());
        assertTrue(model.isOops());
    }

    @Test
    void onTick_delegatesLevelRestartToNavigatorWhenOopsFinishes() {
        final int[] restartCallCount = {0};
        final int[] restartedWithLives = {-1};

        ScreenNavigator stubNavigator = new ScreenNavigator() {
            @Override public void showMainMenu() {}
            @Override public void startNewGame() {}
            @Override public void startLoadedGame(SaveData saveData) {}
            @Override public void restartLevel(int remainingLives) {
                restartCallCount[0]++;
                restartedWithLives[0] = remainingLives;
            }
            @Override public void exitApplication() {}
        };

        GameController navController = new GameController(model, stubNavigator);
        int initialLives = player.getLives();

        player.takeFatalDamage();
        navController.onTick(0.016);
        assertEquals(0, restartCallCount[0]);

        navController.onTick(LevelModel.DEFAULT_OOPS_DURATION + 0.01);

        assertEquals(1, restartCallCount[0]);
        assertEquals(initialLives - 1, restartedWithLives[0]);
        assertFalse(model.isRestartRequested());
    }

    @Test
    void pauseIsIgnoredDuringGameOverState() {
        while (player.getLives() > 1) {
            player.loseLife();
        }

        player.takeFatalDamage();
        controller.onTick(0.016);
        assertTrue(model.isGameOver());

        controller.onPausePressed();

        assertFalse(model.isPaused());
        assertTrue(model.isGameOver());
    }

    @Test
    void onTick_delegatesReturnToMainMenuWhenGameOverFinishes() {
        final int[] showMenuCallCount = {0};

        ScreenNavigator stubNavigator = new ScreenNavigator() {
            @Override
            public void showMainMenu() {
                showMenuCallCount[0]++;
            }

            @Override public void startNewGame() {}
            @Override public void startLoadedGame(SaveData saveData) {}
            @Override public void restartLevel(int remainingLives) {}
            @Override public void exitApplication() {}
        };

        GameController navController = new GameController(model, stubNavigator);
        while (player.getLives() > 1) {
            player.loseLife();
        }

        player.takeFatalDamage();
        navController.onTick(0.016);
        assertEquals(0, showMenuCallCount[0]);

        navController.onTick(LevelModel.DEFAULT_GAME_OVER_DURATION + 0.01);

        assertEquals(1, showMenuCallCount[0]);
        assertFalse(model.isMainMenuRequested());
    }

}
