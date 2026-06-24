package com.overclock.game.systems;

import com.badlogic.gdx.utils.Array;
import com.overclock.game.entities.Player;

/**
 * Level-up choices. On level up the player is offered three of these and picks
 * one, which mutates the player's stats. Keeping each effect in one place makes
 * the build variety easy to read and tune.
 */
public enum Upgrade {
    FIRE_RATE("Overclock Coils", "+20% fire rate") {
        public void apply(Player p) { p.fireRate *= 1.20f; }
    },
    DAMAGE("Hardened Rounds", "+25% damage") {
        public void apply(Player p) { p.bulletDamage *= 1.25f; }
    },
    PIERCE("Rail Tips", "+1 pierce") {
        public void apply(Player p) { p.pierce += 1; }
    },
    MOVE_SPEED("Servo Boost", "+12% move speed") {
        public void apply(Player p) { p.moveSpeed *= 1.12f; }
    },
    BULLET_SPEED("Mag Accelerator", "+18% projectile speed") {
        public void apply(Player p) { p.bulletSpeed *= 1.18f; }
    },
    MAX_HP("Plating", "+25 max HP, heal 25") {
        public void apply(Player p) { p.maxHp += 25f; p.hp += 25f; }
    },
    REPAIR("Nanite Patch", "heal 40 HP") {
        public void apply(Player p) { p.hp = Math.min(p.maxHp, p.hp + 40f); }
    };

    public final String title;
    public final String desc;

    Upgrade(String title, String desc) {
        this.title = title;
        this.desc = desc;
    }

    /** Applies this upgrade's effect to the player. */
    public abstract void apply(Player p);

    /** Picks {@code count} distinct random upgrades to offer on a level up. */
    public static Array<Upgrade> roll(int count) {
        Array<Upgrade> pool = new Array<>(values());
        pool.shuffle();
        Array<Upgrade> out = new Array<>(count);
        for (int i = 0; i < count && i < pool.size; i++) {
            out.add(pool.get(i));
        }
        return out;
    }
}
