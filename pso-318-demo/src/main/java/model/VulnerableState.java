package model;

public class VulnerableState implements DamageState{
    private static final double INVULNERABILITY_DURATION = 3.0;

    @Override
    public void takeDamage(Player player, int amount){
        if (amount <= 0) return;
        player.applyDamage(amount);
        player.setDamageState(new InvulnerableState(INVULNERABILITY_DURATION));
    }

    @Override
    public void update (Player player, double deltaTime){}

    @Override
    public boolean isInvulnerable() {return false;}
}
