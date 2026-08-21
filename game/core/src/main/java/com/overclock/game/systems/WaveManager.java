package com.overclock.game.systems;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.overclock.game.entities.Enemy;

/**
 * Spawns enemies and drives the "overclock" difficulty ramp (the game's dynamic
 * difficulty adjustment, part of the AI requirement). Everything scales off a
 * single clock: {@code elapsed}.
 *
 *   - spawn interval shrinks over time (more enemies, faster)
 *   - enemy stat scale grows over time (tankier, quicker)
 *   - the type mix shifts: GRUNT early, SWARM and the WISP flee-type ramp in
 *
 * The wave number is just elapsed / WAVE_SECONDS, shown to the player as the
 * station's escalating overclock stage.
 */
public class WaveManager {

    public static final float WAVE_SECONDS = 20f;
    private static final int MAX_ENEMIES = 220;       // hard cap keeps frame time flat

    private final float arenaW, arenaH;
    private final Difficulty difficulty;
    private final Pool<Enemy> pool = new Pool<Enemy>() {
        protected Enemy newObject() { return new Enemy(); }
    };

    private float spawnTimer = 0f;
    public float elapsed = 0f;

    public WaveManager(float arenaW, float arenaH, Difficulty difficulty) {
        this.arenaW = arenaW;
        this.arenaH = arenaH;
        this.difficulty = difficulty;
    }

    public int wave() {
        return 1 + (int) (elapsed / WAVE_SECONDS);
    }

    /** Enemy hp/speed multiplier. Starts at 1.0 and climbs on the difficulty's ramp. */
    public float statScale() {
        return 1f + elapsed / difficulty.rampSeconds;
    }

    /** Seconds between spawns right now, shrinking toward the difficulty's floor. */
    private float spawnInterval() {
        return Math.max(difficulty.minInterval,
                difficulty.startInterval - elapsed * difficulty.shrinkPerSecond);
    }

    /** How many enemies to release per spawn tick, growing slowly over time. */
    private int spawnBatch() {
        return 1 + (int) (elapsed / difficulty.batchSeconds);
    }

    public void update(float dt, Array<Enemy> enemies) {
        elapsed += dt;
        spawnTimer -= dt;
        if (spawnTimer <= 0f) {
            spawnTimer += spawnInterval();
            int batch = spawnBatch();
            for (int i = 0; i < batch && enemies.size < MAX_ENEMIES; i++) {
                spawnOne(enemies);
            }
        }
    }

    private void spawnOne(Array<Enemy> enemies) {
        Enemy e = pool.obtain();
        float[] p = edgePoint();
        e.spawn(rollType(), p[0], p[1], statScale());
        e.contactDamage *= difficulty.damageScale;
        enemies.add(e);
    }

    /** Weighted type roll. The mix shifts toward SWARM/WISP as time passes. */
    private Enemy.Type rollType() {
        float t = elapsed;
        float swarmChance = MathUtils.clamp(0.10f + t * 0.006f, 0.10f, 0.50f);
        float wispChance  = MathUtils.clamp((t - 30f) * 0.004f, 0.0f, 0.25f);
        float r = MathUtils.random();
        if (r < wispChance) return Enemy.Type.WISP;
        if (r < wispChance + swarmChance) return Enemy.Type.SWARM;
        return Enemy.Type.GRUNT;
    }

    /** A random point just outside one of the four arena edges. */
    private float[] edgePoint() {
        float x, y, m = 30f;
        switch (MathUtils.random(3)) {
            case 0: x = MathUtils.random(arenaW); y = arenaH + m; break; // top
            case 1: x = MathUtils.random(arenaW); y = -m;        break; // bottom
            case 2: x = -m;        y = MathUtils.random(arenaH);  break; // left
            default: x = arenaW + m; y = MathUtils.random(arenaH); break; // right
        }
        return new float[]{x, y};
    }

    /** Return a dead enemy to the pool for reuse. */
    public void free(Enemy e) {
        pool.free(e);
    }
}
