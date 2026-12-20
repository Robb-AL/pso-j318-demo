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

    public double resolveHorizontalCollision(
            double previousX,
            double targetX,
            double y,
            double width,
            double height
    ) {
        if (targetX == previousX) {
            return targetX;
        }

        double resolvedX = targetX;
        double topY = y;
        double bottomY = y + height;

        for (TerrainSurface surface : surfaces) {
            double surfaceTop = surface.getY();
            double surfaceBottom = surface.getY() + surface.getHeight();

            // Sovrapposizione verticale stretta: appoggiarsi sopra non blocca il movimento su X
            boolean verticalOverlap = bottomY > surfaceTop && topY < surfaceBottom;
            if (!verticalOverlap) {
                continue;
            }

            double surfaceLeft = surface.getX();
            double surfaceRight = surface.getX() + surface.getWidth();

            if (targetX > previousX) {
                // Movimento verso destra -> controllo parete sinistra della superficie
                double previousRight = previousX + width;
                double targetRight = targetX + width;
                if (previousRight <= surfaceLeft && targetRight > surfaceLeft) {
                    resolvedX = Math.min(resolvedX, surfaceLeft - width);
                }
            } else {
                // Movimento verso sinistra -> controllo parete destra della superficie
                if (previousX >= surfaceRight && targetX < surfaceRight) {
                    resolvedX = Math.max(resolvedX, surfaceRight);
                }
            }
        }

        return resolvedX;
    }

}
