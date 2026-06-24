package com.overclock.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.overclock.game.systems.Steering;

/**
 * A corrupted bot. Movement is pure steering (see {@link Steering}):
 *
 *   GRUNT  - seek + light separation. The baseline chaser.
 *   SWARM  - faster, weaker, heavy separation so they spread into a net.
 *   WISP   - the flee type: seeks from range but flees when the player gets
 *            close, so it hovers at mid-distance and is annoying to corner.
 *
 * Enemies do not shoot; they deal contact damage when they touch the player.
 */
public class Enemy {

    public enum Type { GRUNT, SWARM, WISP }

    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public Type type;
    public float radius;
    public float speed;
    public float hp;
    public float contactDamage;
    public boolean alive = false;

    // Steering weights, set per type. Kept public so they are easy to read/tune.
    public float seekWeight;
    public float sepWeight;
    public float sepRadius;
    public float fleeRange; // WISP only: flee when the player is nearer than this

    // Per-enemy scratch vectors so steering never allocates or clobbers others.
    private final Vector2 desired = new Vector2();
    private final Vector2 sep = new Vector2();

    /**
     * Configure this enemy for reuse from the pool. {@code statScale} ramps hp
     * and speed over the run as the station overclocks.
     */
    public void spawn(Type type, float x, float y, float statScale) {
        this.type = type;
        this.pos.set(x, y);
        this.vel.setZero();
        this.alive = true;
        switch (type) {
            case SWARM:
                radius = 9f;  speed = 132f * statScale; hp = 14f * statScale; contactDamage = 8f;
                seekWeight = 1.0f; sepWeight = 1.4f; sepRadius = 26f; fleeRange = 0f;
                break;
            case WISP:
                radius = 11f; speed = 150f * statScale; hp = 20f * statScale; contactDamage = 14f;
                seekWeight = 1.0f; sepWeight = 0.7f; sepRadius = 30f; fleeRange = 170f;
                break;
            case GRUNT:
            default:
                radius = 14f; speed = 92f * statScale;  hp = 34f * statScale; contactDamage = 12f;
                seekWeight = 1.0f; sepWeight = 0.8f; sepRadius = 34f; fleeRange = 0f;
                break;
        }
    }

    /** Steer toward (or, for a cornered WISP, away from) the player and integrate. */
    public void update(float dt, Player player, Array<Enemy> all) {
        if (type == Type.WISP && pos.dst(player.pos) < fleeRange) {
            Steering.flee(pos, player.pos, desired);
        } else {
            Steering.seek(pos, player.pos, desired);
        }
        Steering.separation(this, all, sepRadius, sep);

        desired.scl(seekWeight).add(sep.scl(sepWeight));
        if (desired.len2() > 0.0001f) desired.nor();

        vel.set(desired).scl(speed);
        pos.mulAdd(vel, dt);
    }

    private static final Color C_SWARM = Color.valueOf("ffd24d"); // amber
    private static final Color C_WISP  = Color.valueOf("ff4d8d"); // hot pink
    private static final Color C_GRUNT = Color.valueOf("7fe3ff"); // ice blue

    public Color color() {
        switch (type) {
            case SWARM: return C_SWARM;
            case WISP:  return C_WISP;
            case GRUNT:
            default:    return C_GRUNT;
        }
    }
}
