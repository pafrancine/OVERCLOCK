package com.overclock.game.systems;

/**
 * The four difficulty settings, matching the Operator Network's allowed list
 * exactly ({@link #id} is what gets POSTed to submit.php). HARD is the game's
 * original tuning; NORMAL and EASY relax it and MELTDOWN pushes past it.
 *
 * Each setting only changes the wave pacing and enemy scaling knobs that
 * {@link WaveManager} reads, so one enum row fully describes a difficulty.
 */
public enum Difficulty {

    //                 id          start  min    shrink  ramp  batch  dmg
    EASY(              "easy",     1.6f,  0.40f, 0.007f, 80f,  100f,  0.75f),
    NORMAL(            "normal",   1.3f,  0.30f, 0.008f, 60f,  80f,   0.90f),
    HARD(              "hard",     1.0f,  0.22f, 0.010f, 45f,  60f,   1.00f),
    MELTDOWN(          "meltdown", 0.8f,  0.16f, 0.013f, 34f,  45f,   1.30f);

    /** Wire value for the leaderboard; must stay in the server's allowed set. */
    public final String id;
    /** Seconds between spawns at the start of a run. */
    public final float startInterval;
    /** The spawn interval never shrinks below this. */
    public final float minInterval;
    /** How much the spawn interval shrinks per second of run time. */
    public final float shrinkPerSecond;
    /** Seconds of run time per +1.0 of enemy hp/speed scale. */
    public final float rampSeconds;
    /** Seconds of run time per +1 enemy released each spawn tick. */
    public final float batchSeconds;
    /** Multiplier on enemy contact damage. */
    public final float damageScale;

    Difficulty(String id, float startInterval, float minInterval, float shrinkPerSecond,
               float rampSeconds, float batchSeconds, float damageScale) {
        this.id = id;
        this.startInterval = startInterval;
        this.minInterval = minInterval;
        this.shrinkPerSecond = shrinkPerSecond;
        this.rampSeconds = rampSeconds;
        this.batchSeconds = batchSeconds;
        this.damageScale = damageScale;
    }

    public Difficulty next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public Difficulty previous() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
