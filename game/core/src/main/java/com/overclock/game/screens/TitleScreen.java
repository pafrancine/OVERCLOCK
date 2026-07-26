package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;
import com.overclock.game.net.DevServer;

/** Title + main menu. Routes to gameplay, instructions, and credits. */
public class TitleScreen extends BaseScreen {

    public TitleScreen(OverclockGame game) {
        super(game);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            game.setScreen(new InstructionsScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            game.setScreen(new CreditsScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void render(float delta) {
        handleInput();
        beginFrame();
        game.batch.begin();
        drawCentered("OVERCLOCK", 540f, NEON);
        drawCentered("arena survival // station meltdown imminent", 480f, DIM);
        drawCentered("[ENTER]  start run", 360f, HOT);
        drawCentered("[I]  instructions", 310f, DIM);
        drawCentered("[C]  credits", 260f, DIM);
        drawCentered("[ESC]  quit", 210f, DIM);
        drawCentered(DevServer.statusLine(), 90f,
                DevServer.status() == DevServer.Status.STARTED
                        || DevServer.status() == DevServer.Status.ALREADY_RUNNING ? NEON : DIM);
        game.batch.end();
    }
}
