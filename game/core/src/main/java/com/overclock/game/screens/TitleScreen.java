package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;
import com.overclock.game.net.DevServer;
import com.overclock.game.systems.Difficulty;

/** Title + main menu. Every option works by keyboard or mouse click. */
public class TitleScreen extends BaseScreen {

    public TitleScreen(OverclockGame game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            game.difficulty = game.difficulty.next();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            game.difficulty = game.difficulty.previous();
        }

        beginFrame();
        game.batch.begin();
        drawCentered("OVERCLOCK", 540f, NEON);
        drawCentered("arena survival // station meltdown imminent", 480f, DIM);
        Difficulty d = game.difficulty;
        boolean cycleDifficulty = drawButton("<  difficulty: " + d.id + "  >", 410f,
                d == Difficulty.EASY ? DIM : d == Difficulty.NORMAL ? NEON : HOT);
        boolean start = drawButton("[ENTER]  start run", 350f, HOT);
        drawCentered("[LEFT/RIGHT]  change difficulty", 305f, DIM);
        boolean instructions = drawButton("[I]  instructions", 260f, DIM);
        boolean credits = drawButton("[C]  credits", 215f, DIM);
        boolean quit = drawButton("[ESC]  quit", 170f, DIM);
        drawCentered(DevServer.statusLine(), 90f,
                DevServer.status() == DevServer.Status.STARTED
                        || DevServer.status() == DevServer.Status.ALREADY_RUNNING ? NEON : DIM);
        game.batch.end();

        if (cycleDifficulty) {
            game.difficulty = game.difficulty.next();
        }
        if (start || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        } else if (instructions || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            game.setScreen(new InstructionsScreen(game));
            dispose();
        } else if (credits || Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            game.setScreen(new CreditsScreen(game));
            dispose();
        } else if (quit || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }
}
