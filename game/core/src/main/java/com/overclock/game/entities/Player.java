package com.overclock.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * The maintenance drone. WASD movement, mouse aim, auto-fire. Upgrades mutate
 * the public stat fields directly (see {@link com.overclock.game.systems.Upgrade}).
 */
public class Player {

    public final Vector2 pos = new Vector2();
    public final Vector2 aim = new Vector2(0, 1); // last non-zero aim direction
    public float radius = 13f;

    // Survivability
    public float maxHp = 100f;
    public float hp = 100f;
    private float iframe = 0f;            // seconds of damage immunity remaining
    private static final float IFRAME_TIME = 0.6f;

    // Movement
    public float moveSpeed = 260f;

    // Weapon (auto-fire). fireRate is shots per second.
    public float fireRate = 2.5f;
    public float bulletSpeed = 560f;
    public float bulletDamage = 18f;
    public int pierce = 0;               // extra enemies a bullet passes through
    private float fireCooldown = 0f;

    private final Vector2 move = new Vector2();

    public Player(float x, float y) {
        pos.set(x, y);
    }

    /** Reads input and moves, clamped to the arena bounds. */
    public void update(float dt, float arenaW, float arenaH, Vector2 mouseWorld) {
        move.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.W)) move.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) move.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) move.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) move.x += 1;
        if (move.len2() > 0) {
            move.nor().scl(moveSpeed * dt);
            pos.add(move);
        }
        pos.x = MathUtils.clamp(pos.x, radius, arenaW - radius);
        pos.y = MathUtils.clamp(pos.y, radius, arenaH - radius);

        // Aim toward the mouse; keep the last direction if the cursor sits on us.
        float ax = mouseWorld.x - pos.x, ay = mouseWorld.y - pos.y;
        if (ax * ax + ay * ay > 4f) aim.set(ax, ay).nor();

        if (iframe > 0) iframe -= dt;
        if (fireCooldown > 0) fireCooldown -= dt;
    }

    /** @return true if the weapon is ready to fire this frame (and resets cooldown). */
    public boolean tryFire() {
        if (fireCooldown <= 0f) {
            fireCooldown = 1f / fireRate;
            return true;
        }
        return false;
    }

    /** Applies damage unless still in i-frames. @return true if the hit landed. */
    public boolean damage(float amount) {
        if (iframe > 0) return false;
        hp -= amount;
        iframe = IFRAME_TIME;
        return true;
    }

    public boolean isInvulnerable() {
        return iframe > 0;
    }

    public boolean isDead() {
        return hp <= 0;
    }
}
