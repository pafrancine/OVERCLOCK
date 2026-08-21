package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;

/** Credits screen. Returns to the title. */
public class CreditsScreen extends BaseScreen {

    public CreditsScreen(OverclockGame game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        beginFrame();
        game.batch.begin();
        drawCentered("CREDITS", 580f, NEON);
        drawCentered("OVERCLOCK", 500f, HOT);
        drawCentered("a combined final for CGM 328 and CIS 333", 450f, DIM);
        drawCentered("design / code / art / audio:  Phillip Francine", 390f, DIM);
        drawCentered("engine:  libGDX", 350f, DIM);
        drawCentered("SFX:  synthesized for this project (game/tools/make_sfx.py)", 310f, DIM);
        drawCentered("AI tools:  Claude Code, logged in docs/ai-log.md", 270f, DIM);
        boolean back = drawButton("[ESC]  back", 200f, HOT);
        game.batch.end();

        if (back || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                || Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE)) {
            game.setScreen(new TitleScreen(game));
            dispose();
        }
    }
}
