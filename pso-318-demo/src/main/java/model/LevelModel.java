package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class LevelModel {
    private final Player player;
    private final double groundY;
    private final double moveSpeed;
    private final double jumpImpulse;
    private final double gravity;
    private int requiredStarbits;
    private Npc npc;
    private GameState gameState = new PlayingState();
    public static final double DEFAULT_OOPS_DURATION = 1.5;
    public static final double DEFAULT_GAME_OVER_DURATION = 3.0;
    public static final double DEFAULT_LEVEL_COMPLETED_DURATION = 3.0;  // US-25
    public static final double DEFAULT_CREDITS_DURATION = 12.0;  // US-26
    private boolean mainMenuRequested;
    private boolean saveRequested;  // US-25
    private int currentLevelIndex = 1;
    private boolean lastLevel;  // US-26

    private final double startX;
    private final double startY;
    private boolean restartRequested;

    private boolean movingLeft;
    private boolean movingRight;
    private final int worldWidth = 7000;

    private final List<GameModelListener> listeners = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<Collectible> collectibles = new ArrayList<>();
    private StarbitSpawner starbitSpawner;  // NUOVO
    private StarbitRainEvent starbitRainEvent;  // US-14
    private TerrainMap terrainMap;
    private Set<String> collectedExtraLifeIds = new HashSet<>();

    public LevelModel(
            Player player,
            double groundY,
            double moveSpeed,
            double jumpImpulse,
            double gravity
    ) {
        this.player = player;
        this.groundY = groundY;
        this.moveSpeed = moveSpeed;
        this.jumpImpulse = jumpImpulse;
        this.gravity = gravity;
        this.terrainMap = null;
        this.startX = player.getX();
        this.startY = player.getY();

    }

    public LevelModel(Player player, TerrainMap terrainMap,
                      double moveSpeed, double jumpImpulse, double gravity) {
        this(player, 600.0, moveSpeed, jumpImpulse, gravity);
        this.terrainMap = terrainMap;
    }

    public void addListener(GameModelListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(GameModelListener listener) {
        listeners.remove(listener);
    }

    protected void notifyListeners() {
        for (GameModelListener listener : listeners) {
            listener.onModelUpdated(this);
        }
    }

    public void setMovingLeft(boolean movingLeft) {
        this.movingLeft = movingLeft;
        updateHorizontalVelocity();
    }

    public void setMovingRight(boolean movingRight) {
        this.movingRight = movingRight;
        updateHorizontalVelocity();
    }

    private void updateHorizontalVelocity() {
        if (movingLeft && !movingRight) {
            player.setVx(-moveSpeed);
        } else if (movingRight && !movingLeft) {
            player.setVx(moveSpeed);
        } else {
            player.setVx(0.0);
        }
    }

    public void jumpPlayer() {
        player.jump(jumpImpulse);
    }
    public void resolveGroundCollision() {
        if (terrainMap == null) {
            player.checkGroundCollision(groundY);
            return;
        }

        double currentBottomY = player.getY() + player.getHeight();
        resolveGroundCollision(currentBottomY);
    }

    private void resolveGroundCollision(double previousBottomY) {
        // Keep the old behavior when no terrain map is available
        if (terrainMap == null) {
            player.checkGroundCollision(groundY);
            return;
        }

        double playerLeft = player.getX();
        double playerRight = player.getX() + player.getWidth();

        double currentBottomY = player.getY() + player.getHeight();

        List<TerrainSurface> surfaces = terrainMap.getSurfaces();

        // Check whether the player is already standing on a surface
        if (player.getVerticalState() instanceof GroundedState) {

            boolean supported = false;

            for (TerrainSurface surface : surfaces) {

                boolean horizontalOverlap =
                        playerRight > surface.getX()
                                && playerLeft < surface.getX() + surface.getWidth();

                boolean onSurface =
                        Math.abs(currentBottomY - surface.getY()) < 0.001;

                if (horizontalOverlap && onSurface) {
                    player.setY(surface.getY() - player.getHeight());
                    player.setVy(0.0);
                    supported = true;
                    break;
                }
            }

            // If there is no surface below the player, start falling
            if (!supported) {
                player.setVerticalState(new AirborneState());
            }

            return;
        }

        // Check collision with the underside of floating platforms while jumping
        if (player.getVy() < 0.0) {

            double previousTopY = previousBottomY - player.getHeight();
            double currentTopY = player.getY();

            for (TerrainSurface surface : surfaces) {

                if (!(surface instanceof FloatingPlatform)) {
                    continue;
                }

                boolean horizontalOverlap =
                        playerRight > surface.getX()
                                && playerLeft < surface.getX() + surface.getWidth();

                boolean hitUnderside =
                        previousTopY >= surface.getY() + surface.getHeight()
                                && currentTopY <= surface.getY() + surface.getHeight();

                if (horizontalOverlap && hitUnderside) {
                    player.setY(surface.getY() + surface.getHeight());
                    player.setVy(0.0);
                    return;
                }
            }

            return;
        }

        TerrainSurface landingSurface = null;

        // Search for a surface crossed while falling
        for (TerrainSurface surface : surfaces) {

            boolean horizontalOverlap =
                    playerRight > surface.getX()
                            && playerLeft < surface.getX() + surface.getWidth();

            boolean crossedSurface =
                    previousBottomY <= surface.getY()
                            && currentBottomY >= surface.getY();

            if (horizontalOverlap && crossedSurface) {

                // Select the first surface reached while falling
                if (landingSurface == null
                        || surface.getY() < landingSurface.getY()) {
                    landingSurface = surface;
                }
            }
        }

        // Land on the selected surface
        if (landingSurface != null) {
            player.setY(landingSurface.getY() - player.getHeight());
            player.setVy(0.0);
            player.setVerticalState(new GroundedState());
        }
    }
    public void update(double deltaTime) {
        gameState.update(this, deltaTime);
    }

    void updatePlaying(double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }

        // 1. Horizontal movement with world boundaries
        double previousX = player.getX();
        double nuovaX = previousX + player.getVx() * deltaTime;

        if (nuovaX < 0) {
            nuovaX = 0;
        }

        if (nuovaX > worldWidth - player.getWidth()) {
            nuovaX = worldWidth - player.getWidth();
        }

        // 1b. Horizontal collision against vertical walls of ground segments and platforms
        if (terrainMap != null) {
            nuovaX = terrainMap.resolveHorizontalCollision(
                    previousX, nuovaX, player.getY(), player.getWidth(), player.getHeight()
            );
        }

        player.setX(nuovaX);


        // 2. Free fall motion
        double previousBottomY = player.getY() + player.getHeight();
        player.updateVerticalPhysics(gravity, deltaTime);

// 3. Ground collision
        resolveGroundCollision(previousBottomY);
        checkPitFall();
        if (player.getHealth() <= 0) {
            triggerOops();
            return;
        }


        // Update invulnerability timer (US-08)
        player.updateDamageState(deltaTime);

        // evento "pioggia di frammenti" (US-14): va prima dello spawner, così sceglie la strategia da usare
        if (starbitRainEvent != null) {
            starbitRainEvent.update(deltaTime);
        }

        // comparsa di nuovi frammenti di stelle (US-13), avviene solo in PlayingState
        if (starbitSpawner != null) {
            starbitSpawner.update(this, deltaTime);
        }

        for (Obstacle obstacle : obstacles) {
            if (obstacle instanceof Starbit) {
                ((Starbit) obstacle).update(deltaTime, terrainMap);
            } else {
                obstacle.update(deltaTime);
            }
        }

        // 4. Obstacle collisions
        resolveObstacleCollisions();
        if (player.getHealth() <= 0) {
            triggerOops();
            return;
        }


        // 4b. Collectible collisions
        resolveCollectibleCollisions();

        // 4c. Controllo comparsa componente accanto all'NPC (US-18)
        checkNpcComponentSpawn();

        // 5. Observer notification
        // Observer notification
        notifyListeners();
    }

    public Player getPlayer() {
        return player;
    }

    public double getGroundY() {
        return groundY;
    }

    public TerrainMap getTerrainMap() {
        return terrainMap;
    }

    public int getWorldWidth() {
        return worldWidth;
    }

    public void addObstacle(Obstacle obstacle) {
        if (obstacle != null) {
            obstacles.add(obstacle);
        }
    }

    public List<Obstacle> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    public void resolveObstacleCollisions() {
        for (Obstacle obstacle : obstacles) {
            if (!obstacle.isRemoved() && obstacle.intersects(player)) {
                obstacle.onPlayerContact(player);
            }
        }
        obstacles.removeIf(Obstacle::isRemoved);
    }

    public Set<String> getCollectedExtraLifeIds() {
        return collectedExtraLifeIds;
    }

    public void setCollectedExtraLifeIds(Set<String> collectedExtraLifeIds) {
        if (collectedExtraLifeIds != null) {
            this.collectedExtraLifeIds = collectedExtraLifeIds;
        }
    }

    public void addCollectible(Collectible collectible) {
        if (collectible == null) {
            return;
        }
        if (collectible instanceof ExtraLife extraLife
                && extraLife.getId() != null
                && collectedExtraLifeIds.contains(extraLife.getId())) {
            return;
        }
        collectibles.add(collectible);
    }

    public List<Collectible> getCollectibles() {
        return Collections.unmodifiableList(collectibles);
    }

    public void resolveCollectibleCollisions() {
        for (Collectible collectible : collectibles) {
            if (!collectible.isCollected() && collectible.intersects(player)) {
                collectible.onPlayerCollect(player);
                if (collectible.isCollected()
                        && collectible instanceof ExtraLife extraLife
                        && extraLife.getId() != null) {
                    collectedExtraLifeIds.add(extraLife.getId());
                }
            }
        }
        collectibles.removeIf(Collectible::isCollected);
    }

    public StarbitSpawner getStarbitSpawner() {
        return starbitSpawner;
    }


    public void setStarbitSpawner(StarbitSpawner starbitSpawner) {
        this.starbitSpawner = starbitSpawner;
    }

    public StarbitRainEvent getStarbitRainEvent() {
        return starbitRainEvent;
    }

    public void setStarbitRainEvent(StarbitRainEvent starbitRainEvent) {
        this.starbitRainEvent = starbitRainEvent;
    }

    public int getRequiredStarbits() {
        return requiredStarbits;
    }

    public void setRequiredStarbits(int cost) {
        this.requiredStarbits = cost;
        if (this.npc != null && this.npc.getComponentCost() != cost) {
            this.npc.setComponentCost(cost);
        }
        notifyListeners();
    }
    public Npc getNpc() {
        return npc;
    }

    public void setNpc(Npc npc) {
        this.npc = npc;
        if (npc != null) {
            this.requiredStarbits = npc.getComponentCost();
        }
        notifyListeners();
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        if (gameState != null) {
            this.gameState = gameState;
            notifyListeners();
        }
    }

    public void pause() {
        setGameState(new PausedState());
    }

    public void resume() {
        setGameState(new PlayingState());
    }

    public boolean isPaused() {
        return gameState.isPaused();
    }

    public void checkNpcComponentSpawn() {
        if (npc == null || npc.isComponentSpawned()) {
            return;
        }
        int cost = npc.getComponentCost();
        if (player.getStarbits() >= cost && npc.isPlayerNear(player, 80.0)) {
            double compSize = 28.0;
            double compX = npc.getX() + npc.getWidth() + 16.0;
            double compY = npc.getY() + npc.getHeight() - compSize;
            new ShipComponentCreator(cost, this).spawnCollectible(this, compX, compY, compSize, compSize);
            npc.markComponentSpawned();
            notifyListeners();
        }
    }

    public void completeLevel() {
        movingLeft = false;
        movingRight = false;
        player.setVx(0.0);
        setGameState(new LevelCompletedState(DEFAULT_LEVEL_COMPLETED_DURATION));
    }

    public boolean isLevelCompleted() {
        return gameState instanceof LevelCompletedState;
    }

    /** Fine del timer di congratulazioni (US-25): si passa al prompt di salvataggio. */
    void finishLevelCompleted() {
        setGameState(new SavePromptState());
    }

    public boolean isSavePrompt() {
        return gameState instanceof SavePromptState;
    }

    /**
     * Risposta al prompt di salvataggio (US-25): si torna al menu principale,
     * passando prima per i titoli di coda se era l'ultimo livello (US-26).
     */
    public void answerSavePrompt(boolean save) {
        if (!isSavePrompt()) {
            return;
        }
        saveRequested = save;
        if (lastLevel) {
            setGameState(new CreditsState(DEFAULT_CREDITS_DURATION));
            return;
        }
        requestMainMenu();
    }

    public boolean isSaveRequested() {
        return saveRequested;
    }

    /** Indica se dopo questo livello non ce ne sono altri (US-26). */
    public void setLastLevel(boolean lastLevel) {
        this.lastLevel = lastLevel;
    }

    public boolean isCredits() {
        return gameState instanceof CreditsState;
    }

    /** A che punto sono i titoli di coda, da 0 (inizio) a 1 (fine): serve alla view per farli scorrere (US-26). */
    public double getCreditsProgress() {
        return gameState instanceof CreditsState credits ? credits.getProgress() : 0.0;
    }

    /** Fine dei titoli di coda (US-26): si torna al menu principale. */
    void finishCredits() {
        requestMainMenu();
    }

    private void checkPitFall() {
        double pitThreshold = (terrainMap != null && Double.isFinite(terrainMap.getBottomY()))
                ? terrainMap.getBottomY()
                : Math.max(groundY, 720.0);

        if (player.getY() > pitThreshold) {
            player.takeFatalDamage();
        }
    }
    public void triggerOops() {
        if (isOops() || isGameOver()) {
            return;
        }
        movingLeft = false;
        movingRight = false;
        player.setVx(0.0);
        player.loseLife();
        if (player.getLives() <= 0) {
            triggerGameOver();
            return;
        }
        restartRequested = false;
        setGameState(new OopsState(DEFAULT_OOPS_DURATION));
    }

    void finishOops() {
        respawnPlayer();
        restartRequested = true;
        setGameState(new PlayingState());
    }

    public void respawnPlayer() {
        GameConfig config = GameConfig.getInstance();
        movingLeft = false;
        movingRight = false;
        player.resetForRespawn(
                startX,
                startY,
                config.getInitialHealth(),
                config.getInitialStarbits()
        );
    }

    public boolean isOops() {
        return gameState instanceof OopsState;
    }

    public boolean isRestartRequested() {
        return restartRequested;
    }

    public boolean consumeRestartRequest() {
        if (!restartRequested) {
            return false;
        }
        restartRequested = false;
        return true;
    }

    public double getStartX() {
        return startX;
    }

    public double getStartY() {
        return startY;
    }
    public void triggerGameOver() {
        if (isGameOver()) {
            return;
        }
        movingLeft = false;
        movingRight = false;
        player.setVx(0.0);
        mainMenuRequested = false;
        setGameState(new GameOverState(DEFAULT_GAME_OVER_DURATION));
    }

    void finishGameOver() {
        requestMainMenu();
    }

    public boolean isGameOver() {
        return gameState instanceof GameOverState;
    }

    private void requestMainMenu() {
        mainMenuRequested = true;
        notifyListeners();
    }

    public boolean isMainMenuRequested() {
        return mainMenuRequested;
    }

    public boolean consumeMainMenuRequest() {
        if (!mainMenuRequested) {
            return false;
        }
        mainMenuRequested = false;
        return true;
    }
    public boolean consumeSaveRequest() {
        if (!saveRequested) {
            return false;
        }
        saveRequested = false;
        return true;
    }

    public int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public void setCurrentLevelIndex(int currentLevelIndex) {
        if (currentLevelIndex < 1) {
            throw new IllegalArgumentException("L'indice del livello deve essere >= 1");
        }
        this.currentLevelIndex = currentLevelIndex;
    }

    public SaveData createSaveData() {
        return new SaveData(
                currentLevelIndex + 1,
                player.getLives(),
                player.getStarbits()
        );
    }

}
