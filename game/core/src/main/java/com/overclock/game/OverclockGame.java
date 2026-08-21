package com.overclock.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.overclock.game.audio.Sfx;
import com.overclock.game.screens.TitleScreen;
import com.overclock.game.systems.Difficulty;

/**
 * Entry point for OVERCLOCK. Extends {@link Game} so it can swap between
 * screens (Title -> Game -> GameOver, plus Instructions and Credits).
 *
 * Shared, expensive-to-create resources (batch, shape renderer, font) live
 * here and are reused by every screen, then disposed once at shutdown.
 */
public class OverclockGame extends Game {

    /** Logical design resolution. Screens render against this and the viewport scales it. */
    public static final float WORLD_WIDTH = 1280f;
    public static final float WORLD_HEIGHT = 720f;

    public SpriteBatch batch;
    public ShapeRenderer shapes;
    public BitmapFont font;

    /** Carries the last run's result from GameScreen to GameOverScreen. */
    public RunResult lastRun = new RunResult();

    /** Remembered pilot name so it carries between runs in one session. */
    public String pilotName = "";

    /** Selected on the title screen; sticks for the whole session. */
    public Difficulty difficulty = Difficulty.NORMAL;

    @Override
    public void create() {
        batch = new SpriteBatch();
        // Room for a full spawn cap of enemies plus bullets and particles in one
        // batch. The default (5000 vertices) overflows in late waves and forces
        // extra mid-frame flushes.
        shapes = new ShapeRenderer(20000);
        font = new BitmapFont();
        // The built-in font is a small bitmap; scaled up with the default
        // nearest-neighbor filter it looks blocky. Linear filtering smooths it.
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(1.5f);
        font.setUseIntegerPositions(false);
        Sfx.load();
        setScreen(new TitleScreen(this));
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        batch.dispose();
        shapes.dispose();
        font.dispose();
        Sfx.dispose();
        // Shut down the dev-build PHP server if we were the ones who started it.
        com.overclock.game.net.DevServer.stop();
    }

    /**
     * Simple value holder for a finished run. Populated by GameScreen,
     * read by GameOverScreen, and later posted to the Operator Network.
     */
    public static class RunResult {
        public float timeSurvived = 0f; // seconds
        public int wave = 0;
        public int kills = 0;
        public String difficulty = "normal";
    }
}
