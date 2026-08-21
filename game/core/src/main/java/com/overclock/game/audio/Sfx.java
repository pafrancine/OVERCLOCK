package com.overclock.game.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

/**
 * The game's sound effects (the CGM 328 audio requirement). All six WAVs are
 * synthesized by {@code game/tools/make_sfx.py}, so there is nothing external
 * to license. A sound that fails to load (missing file, broken audio device)
 * becomes a silent no-op instead of crashing the game.
 *
 * Load once at startup, dispose once at shutdown; play from anywhere.
 */
public final class Sfx {

    private static Sound shoot, hit, explode, hurt, levelup, gameover;

    private Sfx() {}

    public static void load() {
        shoot    = load("sfx/shoot.wav");
        hit      = load("sfx/hit.wav");
        explode  = load("sfx/explode.wav");
        hurt     = load("sfx/hurt.wav");
        levelup  = load("sfx/levelup.wav");
        gameover = load("sfx/gameover.wav");
    }

    private static Sound load(String path) {
        try {
            return Gdx.audio.newSound(Gdx.files.internal(path));
        } catch (Exception e) {
            Gdx.app.log("Sfx", "could not load " + path + " (muted): " + e.getMessage());
            return null;
        }
    }

    // Volumes are balanced here so call sites stay one-liners. shoot() fires
    // constantly and sits far below the one-off stingers.
    public static void shoot()    { play(shoot, 0.20f); }
    public static void hit()      { play(hit, 0.45f); }
    public static void explode()  { play(explode, 0.55f); }
    public static void hurt()     { play(hurt, 0.80f); }
    public static void levelUp()  { play(levelup, 0.80f); }
    public static void gameOver() { play(gameover, 0.90f); }

    private static void play(Sound s, float volume) {
        if (s != null) {
            s.play(volume);
        }
    }

    public static void dispose() {
        for (Sound s : new Sound[] { shoot, hit, explode, hurt, levelup, gameover }) {
            if (s != null) {
                s.dispose();
            }
        }
        shoot = hit = explode = hurt = levelup = gameover = null;
    }
}
