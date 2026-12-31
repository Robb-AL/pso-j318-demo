package view;

import model.LevelModel;

import java.awt.Color;

/** Schermata dei titoli di coda (US-26). */
public class CreditsView extends OverlayView {

    public CreditsView(LevelModel model) {
        super(model, Color.WHITE);
    }

    @Override
    protected boolean shouldBeVisible(LevelModel model) {
        return true;
    }
}