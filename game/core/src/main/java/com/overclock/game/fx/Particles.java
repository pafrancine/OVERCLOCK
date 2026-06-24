package com.overclock.game.fx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

/**
 * A small, self-contained particle system for game feel: muzzle flashes, hit
 * sparks, and death bursts. Drawn as fading shrinking squares with ShapeRenderer.
 *
 * This is the hand-rolled version that satisfies the "particle systems" course-
 * tech requirement at the systems level. The polish phase can swap these emitters
 * for LibGDX particle-editor (.p) effects without touching the call sites, which
 * are just emit(...) calls from the combat code.
 */
public class Particles {

    private static class P {
        final Vector2 pos = new Vector2();
        final Vector2 vel = new Vector2();
        float life, maxLife, size;
        final Color color = new Color();
    }

    private final Pool<P> pool = new Pool<P>() {
        protected P newObject() { return new P(); }
    };
    private final Array<P> active = new Array<>();

    private void emit(float x, float y, Color color, int count,
                      float speedMin, float speedMax, float life, float size) {
        for (int i = 0; i < count; i++) {
            P p = pool.obtain();
            float ang = MathUtils.random(MathUtils.PI2);
            float spd = MathUtils.random(speedMin, speedMax);
            p.pos.set(x, y);
            p.vel.set(MathUtils.cos(ang) * spd, MathUtils.sin(ang) * spd);
            p.maxLife = p.life = life * MathUtils.random(0.7f, 1.1f);
            p.size = size;
            p.color.set(color);
            active.add(p);
        }
    }

    /** Bright short burst at the muzzle, biased along the fire direction. */
    public void muzzle(float x, float y, float dirX, float dirY) {
        for (int i = 0; i < 5; i++) {
            P p = pool.obtain();
            float spread = MathUtils.random(-0.4f, 0.4f);
            float spd = MathUtils.random(120f, 260f);
            float c = MathUtils.cos(spread), s = MathUtils.sin(spread);
            float vx = dirX * c - dirY * s, vy = dirX * s + dirY * c;
            p.pos.set(x, y);
            p.vel.set(vx * spd, vy * spd);
            p.maxLife = p.life = 0.12f;
            p.size = 4f;
            p.color.set(1f, 0.95f, 0.6f, 1f);
            active.add(p);
        }
    }

    /** Small spark when a bullet connects. */
    public void hit(float x, float y, Color color) {
        emit(x, y, color, 6, 60f, 200f, 0.25f, 3f);
    }

    /** Bigger burst when an enemy dies. */
    public void burst(float x, float y, Color color) {
        emit(x, y, color, 16, 80f, 320f, 0.45f, 5f);
    }

    public void update(float dt) {
        for (int i = active.size - 1; i >= 0; i--) {
            P p = active.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                active.removeIndex(i);
                pool.free(p);
                continue;
            }
            p.pos.mulAdd(p.vel, dt);
            p.vel.scl(0.90f); // drag
        }
    }

    /** Draw with a ShapeRenderer already begun in Filled mode. */
    public void render(ShapeRenderer sr) {
        for (int i = 0; i < active.size; i++) {
            P p = active.get(i);
            float a = p.life / p.maxLife;
            float s = p.size * a;
            sr.setColor(p.color.r, p.color.g, p.color.b, a);
            sr.rect(p.pos.x - s * 0.5f, p.pos.y - s * 0.5f, s, s);
        }
    }

    public int count() {
        return active.size;
    }
}
