package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;

/**
 * Game over / victory screen. Shows the run summary and offers the restart
 * path. Later this is also where the run gets posted to the Operator Network
 * leaderboard over HTTP.
 */
public class GameOverScreen extends BaseScreen {

    public GameOverScreen(OverclockGame game) {
        super(game);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            game.setScreen(new GameScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.T)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
            dispose();
        }
    }

    @Override
    public void render(float delta) {
        handleInput();
        OverclockGame.RunResult r = game.lastRun;

        beginFrame();
        game.batch.begin();
        drawCentered(r.victory ? "STATION STABILIZED" : "DRONE OFFLINE", 540f,
                r.victory ? NEON : HOT);
        drawCentered(String.format("survived  %.1f s", r.timeSurvived), 440f, DIM);
        drawCentered("wave reached  " + r.wave, 400f, DIM);
        drawCentered("kills  " + r.kills, 360f, DIM);
        drawCentered("[R]  run again", 250f, HOT);
        drawCentered("[T]  title", 205f, DIM);
        // TODO (integration phase): POST run to submit.php and show returned rank.
        game.batch.end();
    }
}
