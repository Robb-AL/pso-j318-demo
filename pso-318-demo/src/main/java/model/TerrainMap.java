package model;

import java.util.ArrayList;
import java.util.List;

public class TerrainMap {
    private final List<TerrainSurface> surfaces = new ArrayList<>();

    public void addComponent(TerrainComponent component) {
        if (component instanceof TerrainSurface) {
            surfaces.add((TerrainSurface) component);
        }
    }

    public List<TerrainSurface> getSurfaces() {
        return new ArrayList<>(surfaces);
    }

    // --- stub fase rossa ---
    public double getBottomY() {
        return 0.0;
    }
}