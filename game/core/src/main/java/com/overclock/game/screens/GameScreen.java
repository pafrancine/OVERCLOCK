package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.overclock.game.OverclockGame;
import com.overclock.game.audio.Sfx;
import com.overclock.game.entities.Bullet;
import com.overclock.game.entities.Enemy;
import com.overclock.game.entities.Player;
import com.overclock.game.fx.Particles;
import com.overclock.game.systems.Upgrade;
import com.overclock.game.systems.WaveManager;

/**
 * The actual game: twin-stick survival. Owns the world (player, enemies,
 * bullets, particles) and the run loop. Two states: PLAYING (everything
 * updates) and LEVEL_UP (world frozen while the player picks an upgrade).
 */
public class GameScreen extends BaseScreen {

    private enum State { PLAYING, LEVEL_UP }

    private static final float ARENA_W = OverclockGame.WORLD_WIDTH;
    private static final float ARENA_H = OverclockGame.WORLD_HEIGHT;

    private final Player player = new Player(ARENA_W / 2f, ARENA_H / 2f);
    private final Array<Enemy> enemies = new Array<>();
    private final Array<Bullet> bullets = new Array<>();
    private final Pool<Bullet> bulletPool = new Pool<Bullet>() {
        protected Bullet newObject() { return new Bullet(); }
    };
    private final Particles particles = new Particles();
    private final WaveManager waves;

    private State state = State.PLAYING;
    private int kills = 0;
    private int level = 1;
    private int killsTowardLevel = 0;
    private Array<Upgrade> offered = new Array<>();

    private final Vector2 mouseWorld = new Vector2();

    public GameScreen(OverclockGame game) {
        super(game);
        waves = new WaveManager(ARENA_W, ARENA_H, game.difficulty);
    }

    /** Rising kill cost per level: 6, 9, 12, ... */
    private int killsNeeded() {
        return 6 + (level - 1) * 3;
    }

    // ---- update ------------------------------------------------------------

    private void update(float dt) {
        // Read the mouse in world space (used for aim). Clamped to the arena so
        // that a cursor sitting in the viewport's letterbox bars, or dragged off
        // the window, still yields a sensible aim direction instead of a wild
        // one that snaps when the cursor comes back.
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouseWorld);
        mouseWorld.x = MathUtils.clamp(mouseWorld.x, 0f, ARENA_W);
        mouseWorld.y = MathUtils.clamp(mouseWorld.y, 0f, ARENA_H);

        if (state == State.LEVEL_UP) {
            handleLevelUpInput();
            return; // world is frozen while choosing
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
            dispose();
            return;
        }

        player.update(dt, ARENA_W, ARENA_H, mouseWorld);

        // Auto-fire toward the aim direction.
        if (player.tryFire()) {
            Bullet b = bulletPool.obtain();
            b.spawn(player.pos.x, player.pos.y,
                    player.aim.x * player.bulletSpeed, player.aim.y * player.bulletSpeed,
                    player.bulletDamage, player.pierce);
            bullets.add(b);
            particles.muzzle(player.pos.x + player.aim.x * player.radius,
                             player.pos.y + player.aim.y * player.radius,
                             player.aim.x, player.aim.y);
            Sfx.shoot();
        }

        waves.update(dt, enemies);

        for (int i = 0; i < enemies.size; i++) {
            enemies.get(i).update(dt, player, enemies);
        }
        for (int i = 0; i < bullets.size; i++) {
            bullets.get(i).update(dt, ARENA_W, ARENA_H);
        }
        particles.update(dt);

        resolveBulletHits();
        resolveContactDamage();
        cull();

        if (player.isDead()) {
            endRun();
        }
    }

    private void resolveBulletHits() {
        for (int bi = 0; bi < bullets.size; bi++) {
            Bullet b = bullets.get(bi);
            if (!b.alive) continue;
            for (int ei = 0; ei < enemies.size; ei++) {
                Enemy e = enemies.get(ei);
                if (!e.alive) continue;
                float rr = b.radius + e.radius;
                // Box reject before the distance test: most enemies are nowhere
                // near any given bullet, and this loop is bullets x enemies.
                float dx = b.pos.x - e.pos.x;
                if (dx > rr || dx < -rr) continue;
                float dy = b.pos.y - e.pos.y;
                if (dy > rr || dy < -rr) continue;
                if (dx * dx + dy * dy <= rr * rr) {
                    e.hp -= b.damage;
                    particles.hit(b.pos.x, b.pos.y, e.color());
                    Sfx.hit();
                    if (e.hp <= 0) {
                        killEnemy(e);
                    }
                    if (b.pierceLeft > 0) {
                        b.pierceLeft--;
                    } else {
                        b.alive = false;
                        break; // bullet spent
                    }
                }
            }
        }
    }

    private void resolveContactDamage() {
        for (int i = 0; i < enemies.size; i++) {
            Enemy e = enemies.get(i);
            if (!e.alive) continue;
            float rr = e.radius + player.radius;
            if (e.pos.dst2(player.pos) <= rr * rr && player.damage(e.contactDamage)) {
                Sfx.hurt();
            }
        }
    }

    private void killEnemy(Enemy e) {
        e.alive = false;
        particles.burst(e.pos.x, e.pos.y, e.color());
        Sfx.explode();
        kills++;
        killsTowardLevel++;
        if (killsTowardLevel >= killsNeeded()) {
            levelUp();
        }
    }

    /** Remove dead bullets/enemies and recycle them to their pools. */
    private void cull() {
        for (int i = enemies.size - 1; i >= 0; i--) {
            if (!enemies.get(i).alive) {
                waves.free(enemies.removeIndex(i));
            }
        }
        for (int i = bullets.size - 1; i >= 0; i--) {
            if (!bullets.get(i).alive) {
                bulletPool.free(bullets.removeIndex(i));
            }
        }
    }

    private void levelUp() {
        level++;
        killsTowardLevel = 0;
        offered = Upgrade.roll(3);
        state = State.LEVEL_UP;
        Sfx.levelUp();
    }

    private void handleLevelUpInput() {
        int pick = -1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1)) pick = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_2)) pick = 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_3)) pick = 2;
        if (pick >= 0 && pick < offered.size) {
            offered.get(pick).apply(player);
            state = State.PLAYING;
        }
    }

    private void endRun() {
        OverclockGame.RunResult r = game.lastRun;
        r.timeSurvived = waves.elapsed;
        r.wave = waves.wave();
        r.kills = kills;
        r.difficulty = game.difficulty.id;
        Sfx.gameOver();
        game.setScreen(new GameOverScreen(game));
        dispose();
    }

    // ---- render ------------------------------------------------------------

    @Override
    public void render(float delta) {
        update(Math.min(delta, 1f / 30f)); // clamp dt so a hitch can't tunnel collisions
        if (game.getScreen() != this) return; // a transition happened in update()

        beginFrame();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapes.setProjectionMatrix(viewport.getCamera().combined);

        drawWorld();
        drawHud();
        if (state == State.LEVEL_UP) {
            drawLevelUp();
        }
    }

    private void drawWorld() {
        game.shapes.begin(ShapeType.Filled);

        // Arena border.
        game.shapes.setColor(0.10f, 0.13f, 0.18f, 1f);
        game.shapes.rect(0, 0, ARENA_W, 6);
        game.shapes.rect(0, ARENA_H - 6, ARENA_W, 6);
        game.shapes.rect(0, 0, 6, ARENA_H);
        game.shapes.rect(ARENA_W - 6, 0, 6, ARENA_H);

        // Bullets.
        game.shapes.setColor(1f, 0.95f, 0.5f, 1f);
        for (int i = 0; i < bullets.size; i++) {
            Bullet b = bullets.get(i);
            game.shapes.circle(b.pos.x, b.pos.y, b.radius, 8);
        }

        // Enemies.
        for (int i = 0; i < enemies.size; i++) {
            Enemy e = enemies.get(i);
            Color c = e.color();
            game.shapes.setColor(c);
            game.shapes.circle(e.pos.x, e.pos.y, e.radius, 12);
        }

        // Player: body + i-frame flash, plus an aim nub.
        if (player.isInvulnerable() && (((int) (waves.elapsed * 20)) % 2 == 0)) {
            game.shapes.setColor(1f, 1f, 1f, 1f);
        } else {
            game.shapes.setColor(0.20f, 0.95f, 0.85f, 1f);
        }
        game.shapes.circle(player.pos.x, player.pos.y, player.radius, 16);
        game.shapes.setColor(1f, 1f, 1f, 1f);
        game.shapes.circle(player.pos.x + player.aim.x * player.radius,
                           player.pos.y + player.aim.y * player.radius, 4f, 8);

        particles.render(game.shapes);
        game.shapes.end();

        // HP bar over the player.
        drawBar(player.pos.x - 18, player.pos.y + player.radius + 8, 36, 5,
                player.hp / player.maxHp, new Color(1f, 0.3f, 0.45f, 1f));
    }

    private void drawBar(float x, float y, float w, float h, float frac, Color fill) {
        frac = MathUtils.clamp(frac, 0f, 1f);
        game.shapes.begin(ShapeType.Filled);
        game.shapes.setColor(0.12f, 0.14f, 0.18f, 1f);
        game.shapes.rect(x, y, w, h);
        game.shapes.setColor(fill);
        game.shapes.rect(x, y, w * frac, h);
        game.shapes.end();
    }

    private void drawHud() {
        game.batch.begin();
        drawAt(String.format("TIME  %05.1f", waves.elapsed), 40f, 700f, NEON);
        drawAt("WAVE  " + waves.wave(), 40f, 662f, HOT);
        drawAt("LVL   " + level + "   (" + killsTowardLevel + "/" + killsNeeded() + ")", 40f, 624f, DIM);
        drawAt("KILLS " + kills, 40f, 586f, DIM);
        drawAt("MODE  " + game.difficulty.id, 40f, 548f, DIM);
        drawAt(String.format("HP  %d/%d", (int) Math.ceil(player.hp), (int) player.maxHp),
                ARENA_W - 220f, 700f, NEON);
        game.batch.end();
    }

    private void drawLevelUp() {
        // Dim the field.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        game.shapes.begin(ShapeType.Filled);
        game.shapes.setColor(0f, 0f, 0f, 0.6f);
        game.shapes.rect(0, 0, ARENA_W, ARENA_H);
        game.shapes.end();

        game.batch.begin();
        drawCentered("LEVEL UP", 560f, NEON);
        drawCentered("choose an upgrade (click or press 1-3)", 515f, DIM);
        float y = 430f;
        int clicked = -1;
        for (int i = 0; i < offered.size; i++) {
            Upgrade u = offered.get(i);
            if (drawButton("[" + (i + 1) + "]  " + u.title + "  -  " + u.desc, y, HOT)) {
                clicked = i;
            }
            y -= 60f;
        }
        game.batch.end();

        if (clicked >= 0) {
            offered.get(clicked).apply(player);
            state = State.PLAYING;
        }
    }

    @Override
    public void dispose() {
        // Pooled objects share no native resources; nothing to free here.
    }
}
