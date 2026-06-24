package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.overclock.game.OverclockGame;

/**
 * Gameplay screen. SCAFFOLD STAGE: the screen flow, camera, HUD, and the
 * update/render split are wired so the game loop is complete and testable.
 * The actual systems (player controller, wave spawner, steering AI, combat,
 * particles, upgrades) get built on top of this in the game-core phase.
 *
 * For now: a run timer advances, [K] simulates death, [ESC] aborts to title.
 */
public class GameScreen extends BaseScreen {

    private float elapsed = 0f;
    private int wave = 1;
    private int kills = 0;

    public GameScreen(OverclockGame game) {
        super(game);
    }

    /** All gameplay state advances here, isolated from drawing. */
    private void update(float delta) {
        elapsed += delta;
        // Placeholder ramp: a new wave every 20 seconds. Real spawner replaces this.
        wave = 1 + (int) (elapsed / 20f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
            endRun(false);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
            dispose();
        }
    }

    /** Records the result and hands off to the game-over screen. */
    private void endRun(boolean victory) {
        OverclockGame.RunResult r = game.lastRun;
        r.timeSurvived = elapsed;
        r.wave = wave;
        r.kills = kills;
        r.victory = victory;
        game.setScreen(new GameOverScreen(game));
        dispose();
    }

    @Override
    public void render(float delta) {
        update(delta);

        beginFrame();
        game.batch.begin();
        // HUD
        drawAt(String.format("TIME  %05.1f", elapsed), 40f, 690f, NEON);
        drawAt("WAVE  " + wave, 40f, 650f, HOT);
        drawAt("KILLS " + kills, 40f, 610f, DIM);

        drawCentered("[ gameplay systems land here next phase ]", 380f, DIM);
        drawCentered("[K] simulate death     [ESC] abort to title", 330f, HOT);
        game.batch.end();
    }
}
