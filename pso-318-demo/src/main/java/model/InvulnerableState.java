package model;

public class InvulnerableState implements DamageState {
    private double remainingTime;

    public InvulnerableState (double duration) {this.remainingTime = duration;}

    public double getRemainingTime() {return this.remainingTime;}

    @Override
    public void takeDamage (Player player, int amount) {}

    @Override
    public void update(Player player, double deltaTime){
        if (deltaTime <= 0) return;
        remainingTime -= deltaTime;
        if (remainingTime <= 0) player.setDamageState(new VulnerableState());
    }

    @Override
    public boolean isInvulnerable(){return true;}
}
