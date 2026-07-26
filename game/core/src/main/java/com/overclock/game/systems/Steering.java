package com.overclock.game.systems;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.overclock.game.entities.Enemy;

/**
 * Hand-rolled steering behaviors for the in-game AI (CGM 328 AI requirement).
 *
 * Every method writes a UNIT direction vector into the caller-provided {@code out}
 * and returns it, so there is no hidden state and nothing to allocate per call.
 * The enemy update code combines these with weights it can explain out loud:
 *
 *   desired = seek(player) * seekWeight  +  separation(neighbors) * sepWeight
 *
 * That is the whole "AI". No pathfinding, no library, no black box.
 */
public final class Steering {

    private Steering() {}

    /** Unit vector pointing from {@code self} toward {@code target}. */
    public static Vector2 seek(Vector2 self, Vector2 target, Vector2 out) {
        out.set(target).sub(self);
        if (out.len2() > 0.0001f) out.nor();
        return out;
    }

    /** Unit vector pointing from {@code target} away, the opposite of seek. */
    public static Vector2 flee(Vector2 self, Vector2 target, Vector2 out) {
        out.set(self).sub(target);
        if (out.len2() > 0.0001f) out.nor();
        return out;
    }

    /**
     * Crowd-avoidance: sum of vectors pushing {@code me} away from every neighbor
     * within {@code radius}, weighted so closer neighbors push harder. This is what
     * keeps the swarm from collapsing into a single point on top of the player.
     */
    public static Vector2 separation(Enemy me, Array<Enemy> others, float radius, Vector2 out) {
        out.setZero();
        float r2 = radius * radius;
        float mx = me.pos.x, my = me.pos.y;
        for (int i = 0; i < others.size; i++) {
            Enemy o = others.get(i);
            if (o == me) continue;

            // Cheap box reject first. Separation only reaches ~30 units, so at a
            // full spawn cap the vast majority of pairs are nowhere near each
            // other and are not worth a multiply, let alone a square root.
            float dx = mx - o.pos.x;
            if (dx > radius || dx < -radius) continue;
            float dy = my - o.pos.y;
            if (dy > radius || dy < -radius) continue;

            float d2 = dx * dx + dy * dy;
            if (d2 > 0.0001f && d2 < r2) {
                // 1/distance falloff: nearer neighbors contribute a longer push.
                // (dx/d) * (1 - d/radius), folded so we take one square root.
                float d = (float) Math.sqrt(d2);
                float w = (1f - d / radius) / d;
                out.x += dx * w;
                out.y += dy * w;
            }
        }
        if (out.len2() > 0.0001f) out.nor();
        return out;
    }
}
