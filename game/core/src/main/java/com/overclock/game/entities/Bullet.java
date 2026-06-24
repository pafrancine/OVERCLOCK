package com.overclock.game.entities;

import com.badlogic.gdx.math.Vector2;

/**
 * A player projectile. Reused from a pool in GameScreen: {@link #alive} false
 * means the slot is free. {@link #pierceLeft} lets a bullet pass through that
 * many extra enemies before dying.
 */
public class Bullet {

    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public float radius = 5f;
    public float damage = 0f;
    public int pierceLeft = 0;
    public boolean alive = false;

    public void spawn(float x, float y, float vx, float vy, float damage, int pierce) {
        pos.set(x, y);
        vel.set(vx, vy);
        this.damage = damage;
        this.pierceLeft = pierce;
        this.alive = true;
    }

    public void update(float dt, float arenaW, float arenaH) {
        if (!alive) return;
        pos.mulAdd(vel, dt);
        // Cull once off the arena (with a small margin).
        if (pos.x < -20 || pos.x > arenaW + 20 || pos.y < -20 || pos.y > arenaH + 20) {
            alive = false;
        }
    }
}
