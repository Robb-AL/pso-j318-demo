package view;

import model.LevelModel;

import javax.swing.Box;
import java.awt.Color;

/** Schermata di congratulazioni mostrata al completamento del livello (US-25). */
public class LevelCompletedView extends OverlayView {
    private static final Color ACCENT = new Color(80, 240, 180);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);

    public LevelCompletedView(LevelModel model) {
        super(model, ACCENT);

        cardPanel.add(createLabel("CONGRATULAZIONI!", 30, ACCENT));
        cardPanel.add(Box.createVerticalStrut(12));
        cardPanel.add(createLabel("Livello completato", 16, TEXT_COLOR));
    }

    @Override
    protected boolean shouldBeVisible(LevelModel model) {
        return model.isLevelCompleted();
    }
}
