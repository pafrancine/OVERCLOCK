package com.overclock.game.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.Gdx;
import com.overclock.game.OverclockGame;

/**
 * Shared base for every screen: owns a scaling viewport and exposes small
 * helpers for the dark-neon menu look so the individual screens stay short.
 */
public abstract class BaseScreen extends ScreenAdapter {

    protected final OverclockGame game;
    protected final Viewport viewport;
    protected final GlyphLayout layout = new GlyphLayout();

    // Shared neon palette, matched to the web app's theme.
    protected static final Color NEON = new Color(0.20f, 0.95f, 0.85f, 1f);
    protected static final Color HOT = new Color(1f, 0.30f, 0.55f, 1f);
    protected static final Color DIM = new Color(0.55f, 0.60f, 0.70f, 1f);
    protected static final Color BG = new Color(0.04f, 0.05f, 0.08f, 1f);

    protected BaseScreen(OverclockGame game) {
        this.game = game;
        this.viewport = new FitViewport(OverclockGame.WORLD_WIDTH, OverclockGame.WORLD_HEIGHT);
    }

    /** Clears to the background color and applies the viewport camera to the batch. */
    protected void beginFrame() {
        Gdx.gl.glClearColor(BG.r, BG.g, BG.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        game.batch.setProjectionMatrix(viewport.getCamera().combined);
    }

    /** Draws text horizontally centered at world-x center, at the given y. */
    protected void drawCentered(String text, float y, Color color) {
        game.font.setColor(color);
        layout.setText(game.font, text);
        game.font.draw(game.batch, text, (OverclockGame.WORLD_WIDTH - layout.width) / 2f, y);
    }

    /** Draws left-aligned text at the given position. */
    protected void drawAt(String text, float x, float y, Color color) {
        game.font.setColor(color);
        game.font.draw(game.batch, text, x, y);
    }

    private final Vector2 mouse = new Vector2();

    /**
     * Draws centered text that doubles as a button: hovering brightens it and
     * a click returns true. Immediate-mode, so callers should collect the
     * result and act only after {@code batch.end()} (screen switches mid-batch
     * are unsafe).
     */
    protected boolean drawButton(String text, float y, Color color) {
        layout.setText(game.font, text);
        float x = (OverclockGame.WORLD_WIDTH - layout.width) / 2f;
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouse);
        boolean hover = mouse.x >= x - 10f && mouse.x <= x + layout.width + 10f
                && mouse.y >= y - layout.height - 10f && mouse.y <= y + 10f;
        game.font.setColor(hover ? Color.WHITE : color);
        game.font.draw(game.batch, text, x, y);
        return hover && Gdx.input.justTouched();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
