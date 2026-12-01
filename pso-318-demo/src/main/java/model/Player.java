package model;

public class Player {
    private double x;
    private double y;
    private final double width;
    private final double height;

    private double vx;
    private double vy;
    private boolean grounded;

    private int lives;
    private int health;
    private int starbits;

    private PlayerState state;

    public Player(double x, double y, double width, double height) {
        this(x, y, width, height, 5, 4, 0);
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
        this.lives = lives;
        this.health = health;
        this.starbits = starbits;
        this.grounded = true;
        this.state = new GroundedState();
    }

    public void setState(PlayerState state) {
        if (state != null) {
            this.state = state;
        }
    }
    public void setX(double x) {this.x = x;}
    public void setY(double y) {this.y = y;}
    public void setVx(double vx) {this.vx = vx;}
    public void setVy(double vy) {this.vy = vy;}


    public double getX() {return this.x;}
    public double getY() {return this.y;}
    public double getWidth() {return width; }
    public double getHeight() {return height; }
    public double getVx() {return this.vx; }
    public double getVy() {return this.vy; }
    public int getLives(){return this.lives;}
    public int getHealth(){return this.health;}
    public int getStarbits(){return this.starbits;}
    public boolean isGrounded() {return grounded;}
    public PlayerState getState() {return state;}

    public void moveHorizontally(double deltaX){
        this.x += deltaX;
    }
    public void jump(double jumpImpulse) {
        state.jump(this, jumpImpulse);
    }
    public void updateVerticalPhysics(double gravity, double deltaTime) {
        state.updateVerticalPhysics(this, gravity, deltaTime);
    }
    public void setGrounded(boolean grounded) {
        this.grounded = grounded;
        if (grounded) {
            this.state = new GroundedState();
        } else if (!(this.state instanceof AirborneState)) {
            this.state = new AirborneState();
        }
    }
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        this.health = Math.max(0, this.health - amount);
    }


}
