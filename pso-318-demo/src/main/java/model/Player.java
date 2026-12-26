package model;

public class Player {
    public static final int MAX_LIVES = 99;
    public static final int MAX_HEALTH = 4;
    private double x;
    private double y;
    private final double width;
    private final double height;

    private double vx;
    private double vy;

    private int lives;
    private int health;
    private int starbits;

    private VerticalState verticalState;
    private DamageState damageState;

    public Player(double x, double y, double width, double height) {
        this(x, y, width, height,
                GameConfig.getInstance().getInitialLives(),
                GameConfig.getInstance().getInitialHealth(),
                GameConfig.getInstance().getInitialStarbits()
        );
    }

    public Player(
            double x,
            double y,
            double width,
            double height,
            int lives,
            int health,
            int starbits
    ) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.lives = Math.min(MAX_LIVES, Math.max(0, lives));
        this.health = Math.min(MAX_HEALTH, Math.max(0, health));
        this.starbits = starbits;
        this.verticalState = new GroundedState();
        this.damageState = new VulnerableState();
    }

    public void setVerticalState(VerticalState verticalState) {
        if (verticalState != null) {
            this.verticalState = verticalState;
        }
    }
    public void setX(double x) {this.x = x;}
    public void setY(double y) {this.y = y;}
    public void setVx(double vx) {this.vx = vx;}
    public void setVy(double vy) {this.vy = vy;}
    public void setDamageState(DamageState damageState){
        if (damageState != null) this.damageState = damageState;
    }


    public double getX() {return this.x;}
    public double getY() {return this.y;}
    public double getWidth() {return width; }
    public double getHeight() {return height; }
    public double getVx() {return this.vx; }
    public double getVy() {return this.vy; }
    public int getLives(){return this.lives;}
    public int getHealth(){return this.health;}
    public int getStarbits(){return this.starbits;}
    public VerticalState getVerticalState() {return this.verticalState;}
    public DamageState getDamageState() {return this.damageState;}

    public void moveHorizontally(double deltaX){
        this.x += deltaX;
    }
    public void jump(double jumpImpulse) {
        verticalState.jump(this, jumpImpulse);
    }
    public void updateVerticalPhysics(double gravity, double deltaTime) {
        verticalState.updateVerticalPhysics(this, gravity, deltaTime);
    }
    public void checkGroundCollision(double groundY) {
        verticalState.checkGroundCollision(this, groundY);
    }

    public boolean isInvulnerable(){return this.damageState.isInvulnerable();}
    public void updateDamageState(double deltaTime){this.damageState.update(this, deltaTime);}

    public void takeDamage(int amount) {this.damageState.takeDamage(this, amount);}

    public void takeFatalDamage () {this.health = 0;}
    public void loseLife() {
        this.lives = Math.max(0, this.lives -1);
    }
    void applyDamage(int amount){
        if (amount <= 0) return;
        this.health = Math.max(0, this.health - amount);
    }

    /** US-16: aggiunge frammenti di stelle raccolti al contatore (valuta per gli NPC). */
    public void addStarbits(int amount) {
        if (amount <= 0) {
            return;
        }
        this.starbits += amount;
    }
    public boolean spendStarbits(int amount) {
        if (amount < 0 || this.starbits < amount) {
            return false;
        }
        this.starbits -= amount;
        return true;
    }

    public void addLife(int amount) {                // <-- AGGIUNGI DA QUI
        if (amount <= 0) {
            return;
        }
        this.lives = Math.min(MAX_LIVES, this.lives + amount);
    }
    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        this.health = Math.min(MAX_HEALTH, this.health + amount);
    }
    public void resetForRespawn(double startX, double startY, int health, int starbits) {
        this.x = startX;
        this.y = startY;
        this.vx = 0.0;
        this.vy = 0.0;
        this.health = Math.min(MAX_HEALTH, Math.max(0, health));
        this.starbits = Math.max(0, starbits);
        this.verticalState = new GroundedState();
        this.damageState = new VulnerableState();
    }

}
