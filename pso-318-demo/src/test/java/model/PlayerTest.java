package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    private Player player;
    private static final double tolerance = 0.0001;
    @BeforeEach
    void setUp() {
        player = new Player(100.0, 200.0, 32.0, 32.0);
    }

    @Test
    void initialValuesAreSetCorrectly() {

        assertEquals(100.0, player.getX(), tolerance);
        assertEquals(200.0, player.getY(), tolerance);
        assertEquals(32.0, player.getWidth(), tolerance);
        assertEquals(32.0, player.getHeight(), tolerance);
        assertEquals(0.0, player.getVx(), tolerance);
        assertEquals(0.0, player.getVy(), tolerance);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(5, player.getLives());
        assertEquals(4, player.getHealth());
        assertEquals(0, player.getStarbits());
    }

    @Test
    void shouldMoveHorizontallyForwardAndBackward() {
        player.moveHorizontally(25.0);
        assertEquals(125.0, player.getX(), tolerance);

        player.moveHorizontally(-40.0);
        assertEquals(85.0, player.getX(), tolerance);
    }

    @Test
    void shouldJumpWhenGroundedAndTransitionToAirborneState() {
        double jumpImpulse = 300.0;

        player.jump(jumpImpulse);

        assertInstanceOf(AirborneState.class, player.getVerticalState());
        assertEquals(-300.0, player.getVy(), tolerance);
    }

    @Test
    void shouldNotJumpAgainWhileAirborne() {
        player.jump(300.0);
        double vyAfterFirstJump = player.getVy();
        double yBeforeSecondJump = player.getY();

        // Tentativo di doppio salto in aria
        player.jump(300.0);

        assertInstanceOf(AirborneState.class, player.getVerticalState());
        assertEquals(vyAfterFirstJump, player.getVy(), tolerance);
        assertEquals(yBeforeSecondJump, player.getY(), tolerance);
    }

    @Test
    void shouldApplyGravityAndUpdateVerticalPositionWhenAirborne() {
        player.setVerticalState(new AirborneState());
        player.setVy(0.0);
        double gravity = 800.0;
        double deltaTime = 0.5;

        player.updateVerticalPhysics(gravity, deltaTime);

        // newVy = 0 + 800 * 0.5 = 400.0; newY = 200 + 400 * 0.5 = 400.0
        assertEquals(400.0, player.getVy(), tolerance);
        assertEquals(400.0, player.getY(), tolerance);
    }

    @Test
    void shouldKeepVerticalVelocityZeroWhenGrounded() {
        player.setVy(150.0);

        player.updateVerticalPhysics(800.0, 0.5);

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(200.0, player.getY(), tolerance);
    }

    @Test
    void shouldTransitionToAirborneAndFallWhenGroundDisappears() {
        // Nel setUp() player è a y = 200.0 (bottomY = 232.0) in GroundedState
        player.checkGroundCollision(400.0);

        assertInstanceOf(AirborneState.class, player.getVerticalState());

        // Al tick fisico successivo deve applicare la gravità e scendere
        player.updateVerticalPhysics(800.0, 0.5);
        assertEquals(400.0, player.getVy(), tolerance);
        assertEquals(400.0, player.getY(), tolerance);
    }


    @Test
    void shouldIgnoreNullStateWhenSettingState() {
        VerticalState previousState = player.getVerticalState();

        player.setVerticalState(null);

        assertSame(previousState, player.getVerticalState());
    }
    @Test
    void shouldDecreaseHealthWhenTakingDamage() {
        player.takeDamage(1);
        assertEquals(3, player.getHealth());
    }

    @Test
    void shouldNotDropHealthBelowZero() {
        player.takeDamage(10);
        assertEquals(0, player.getHealth());
    }

    @Test
    void shouldIgnoreNonPositiveDamage() {
        player.takeDamage(0);
        player.takeDamage(-2);
        assertEquals(4, player.getHealth());
    }
    @Test
    void shouldIncreaseLivesByOneWhenAddingLife() {
        player.addLife(1);
        assertEquals(6, player.getLives());
    }

    @Test
    void shouldCapLivesAtNinetyNine() {
        Player richPlayer = new Player(100.0, 200.0, 32.0, 32.0, 99, 4, 0);
        richPlayer.addLife(1);
        assertEquals(99, richPlayer.getLives());
    }

    @Test
    void shouldIgnoreNonPositiveLifeAddition() {
        player.addLife(0);
        player.addLife(-1);
        assertEquals(5, player.getLives());
    }


    @Test
    void shouldStartInVulnerableDamageState(){
        assertInstanceOf(VulnerableState.class, player.getDamageState());
        assertFalse(player.isInvulnerable());
    }

    @Test
    void shouldBecomeInvulnerableAfterTakingDamageAndIgnoreSubsequentObstacleDamage(){
        player.takeDamage(1);

        assertEquals(3, player.getHealth());
        assertTrue(player.isInvulnerable());

        player.takeDamage(1);
        assertEquals(3, player.getHealth());
    }

    @Test
    void shouldTakeUnblockableDamageEvenWhileInvulnerable(){
        player.takeDamage(1);
        assertEquals(3, player.getHealth());
        assertTrue(player.isInvulnerable());

        player.takeFatalDamage();
        assertEquals(0, player.getHealth());
    }

    @Test
    void shouldTakeDamageAgainAfterThreeSecondsOfInvulnerability(){
        player.takeDamage(1);
        assertEquals(3, player.getHealth());
        assertTrue(player.isInvulnerable());

        player.updateDamageState(3.0);
        assertFalse(player.isInvulnerable());
        assertInstanceOf(VulnerableState.class, player.getDamageState());

        player.takeDamage(1);
        assertEquals(2, player.getHealth());
    }
    @Test
    void shouldHealUpToMaximumHealthOfFour() {
        player.takeDamage(2); // 2
        player.heal(1);
        assertEquals(3, player.getHealth());

        player.heal(5);
        assertEquals(4, player.getHealth());

        player.heal(1);
        assertEquals(4, player.getHealth());
    }

    @Test
    void loseLifeDecrementsLives() {
        player.loseLife();
        assertEquals(4, player.getLives());
    }

    @Test
    void shouldLivesStayNonNegative() {
        Player player = new Player(0.0, 0.0, 32.0, 32.0, 1, 4, 0);
        player.loseLife();
        player.loseLife();

        assertEquals(0, player.getLives());
    }

    @Test
    void takeFatalDamage_setsHealthToZeroWithoutDecrementingLivesDirectly() {
        int initialLives = player.getLives();

        player.takeFatalDamage();

        assertEquals(0, player.getHealth());
        assertEquals(initialLives, player.getLives());
    }

    @Test
    void resetForRespawn_restoresPositionHealthStarbitsAndStates() {
        player.setX(450.0);
        player.setY(350.0);
        player.setVx(250.0);
        player.setVy(-100.0);
        player.addStarbits(15);
        player.setVerticalState(new AirborneState());
        player.setDamageState(new InvulnerableState(3.0));
        player.takeFatalDamage();

        player.resetForRespawn(100.0, 200.0, 4, 0);

        assertEquals(100.0, player.getX(), tolerance);
        assertEquals(200.0, player.getY(), tolerance);
        assertEquals(0.0, player.getVx(), tolerance);
        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(4, player.getHealth());
        assertEquals(0, player.getStarbits());
        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertFalse(player.isInvulnerable());
    }
}