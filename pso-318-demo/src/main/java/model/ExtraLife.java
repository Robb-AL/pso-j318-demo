package model;

public class ExtraLife extends Collectible {
    private static final int LIFE_BONUS = 1;
    private final String id;

    public ExtraLife(String id, double x, double y, double width, double height) {

        super(x, y, width, height);
        this.id = id;
    }

    public String getId() {return id;}

    @Override
    public void onPlayerCollect(Player player) {
        if (!isCollected() && player != null) {
            player.addLife(LIFE_BONUS);
            markCollected();
        }
    }
}

