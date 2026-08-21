package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;

/** How-to-play screen. Returns to the title. */
public class InstructionsScreen extends BaseScreen {

    public InstructionsScreen(OverclockGame game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        beginFrame();
        game.batch.begin();
        drawCentered("INSTRUCTIONS", 600f, NEON);
        float x = 280f;
        drawAt("Objective:  survive the swarm as the station overclocks to meltdown.", x, 510f, DIM);
        drawAt("Move:       W A S D", x, 450f, NEON);
        drawAt("Aim/Fire:   mouse (auto-fire toward the cursor)", x, 410f, NEON);
        drawAt("Level up:   every few kills, choose 1 of 3 upgrades", x, 370f, NEON);
        drawAt("Danger:     bots deal contact damage; they do not shoot", x, 330f, HOT);
        drawAt("Goal:       last as long as you can; difficulty ramps over time", x, 290f, DIM);
        drawAt("Modes:      easy / normal / hard / meltdown, picked on the title screen", x, 250f, DIM);
        boolean back = drawButton("[ESC]  back", 180f, HOT);
        game.batch.end();

        if (back || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE)) {
            game.setScreen(new TitleScreen(game));
            dispose();
        }
    }
}
