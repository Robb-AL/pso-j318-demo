package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OopsieStateTest {
    package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

    class OopsieStateTest {

        @Test
        void shouldNotBePaused() {
            OopsieState state = new OopsieState(1.5);
            assertFalse(state.isPaused());
        }

        @Test
        void shouldRejectNonPositiveDuration() {
            assertThrows(IllegalArgumentException.class, () -> new OopsieState(0.0));
            assertThrows(IllegalArgumentException.class, () -> new OopsieState(-1.0));
        }

        @Test
        void shouldKeepStateUntilDurationElapsesAndThenRespawnIntoPlayingState() {
            Player player = new Player(450.0, 368.0, 32.0, 32.0, 3, 0, 12);
            LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
            OopsieState state = new OopsieState(1.5);
            model.setGameState(state);

            state.update(model, 1.0);
            assertInstanceOf(OopsieState.class, model.getGameState());
            assertEquals(3, player.getLives());

            state.update(model, 0.5);
            assertInstanceOf(PlayingState.class, model.getGameState());
            assertEquals(2, player.getLives());
            assertEquals(GameConfig.getInstance().getInitialHealth(), player.getHealth());
            assertEquals(GameConfig.getInstance().getInitialStarbits(), player.getStarbits());
        }
    }

}
