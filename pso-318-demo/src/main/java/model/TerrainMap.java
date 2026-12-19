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

    public double getBottomY() {
        double bottom = Double.NEGATIVE_INFINITY;
        for (TerrainSurface surface : surfaces) {
            bottom = Math.max(bottom, surface.getY() + surface.getHeight());
        }
        return surfaces.isEmpty() ? Double.POSITIVE_INFINITY : bottom;
    }
}
