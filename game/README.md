# OVERCLOCK (CGM 328)

Top-down arena survival game. Java + LibGDX, desktop via the lwjgl3 launcher.

## Run it

From this `game/` folder:

```
./gradlew lwjgl3:run        # macOS / Linux
gradlew.bat lwjgl3:run      # Windows
```

In Android Studio: open the `game/` folder as a Gradle project, let it sync, then run the `lwjgl3:run` Gradle task (or run `Lwjgl3Launcher` directly).

Requires a JDK 17 or newer. The Gradle wrapper downloads everything else on first run.

## Build a runnable jar

```
./gradlew lwjgl3:jar
# output: lwjgl3/build/libs/OVERCLOCK-1.2.1.jar
java -jar lwjgl3/build/libs/OVERCLOCK-1.2.1.jar
```

## Build a Windows exe (no Java needed to play)

`jpackage` (bundled with JDK 16+) wraps the jar and a trimmed Java runtime
into a native launcher:

```
./gradlew lwjgl3:jar
mkdir -p build/jpackage-input && cp lwjgl3/build/libs/OVERCLOCK-*.jar build/jpackage-input/
jpackage --type app-image --name OVERCLOCK --app-version 1.2.1 \
         --input build/jpackage-input --main-jar OVERCLOCK-1.2.1.jar \
         --dest build/jpackage-out --vendor "Phillip Francine"
# result: build/jpackage-out/OVERCLOCK/OVERCLOCK.exe  (zip the folder to share)
```

The app-image is ~166 MB (~67 MB zipped) because it carries its own runtime,
so it is distributed as a GitHub Release asset rather than committed to the
repo. The tracked release artifact stays the much smaller jar in `/dist`.

## Controls

| Screen | Keys |
|---|---|
| Title | `ENTER` start, `LEFT`/`RIGHT` difficulty, `I` instructions, `C` credits, `ESC` quit |
| Gameplay | `WASD` move, mouse to aim (auto-fire). `ESC` abort to title |
| Level up | `1` / `2` / `3` to pick an upgrade |
| Game over | `R` run again, `T` title |

All menu options can also be clicked with the mouse (they highlight on hover).
On the game-over screen, typing stays disabled until every key from the run is
released, so a held movement key cannot spill into the name field.

## Project structure

```
game/
├── core/    platform-agnostic game code
│   └── src/main/java/com/overclock/game/
│       ├── OverclockGame.java        Game subclass, shared resources, RunResult
│       ├── screens/                  Title, Instructions, Game, GameOver, Credits
│       ├── entities/                 Player, Enemy, Bullet
│       ├── systems/                  Steering, WaveManager, Upgrade
│       ├── fx/                       Particles
│       ├── audio/                    Sfx (loads and plays the WAVs)
│       └── net/                      LeaderboardClient, DevServer
├── lwjgl3/  desktop launcher (Lwjgl3Launcher.java)
├── assets/  sfx/ WAVs (working dir at runtime, packed into the jar)
└── tools/   make_sfx.py, regenerates every sound in assets/sfx/
```

## Rubric mapping

- **Complete game loop:** title + instructions, gameplay with a clear objective (endless survival with a difficulty ramp), game over screen, restart path.
- **Course-tech feature:** particle systems (hit sparks, death bursts, muzzle flashes), hand-rolled in `fx/Particles.java`.
- **In-game AI:** hand-rolled steering (seek + separation, flee on one enemy type) plus wave scaling as dynamic difficulty. Explainable, no black box.
- **Audio + credits + smooth performance:** six SFX (fire, hit, kill, hurt, level up, game over) via `audio/Sfx.java`, a credits screen, 60 FPS 2D rendering.

## Gameplay systems (implemented)

- **Player** (`entities/Player.java`): WASD movement clamped to the arena, mouse aim, auto-fire on a cooldown, i-frames on hit.
- **Enemies + steering AI** (`entities/Enemy.java`, `systems/Steering.java`): three archetypes built from hand-rolled seek + separation. GRUNT (chaser), SWARM (fast, heavy separation), WISP (the flee type: hovers at mid-range, flees when cornered). No pathfinding library.
- **Wave spawner + overclock ramp** (`systems/WaveManager.java`): the dynamic difficulty. Spawn rate, enemy stats, and the type mix all scale off a single run clock. Pooled enemies, hard cap for stable frame time.
- **Difficulty settings** (`systems/Difficulty.java`): easy / normal / hard / meltdown, chosen on the title screen. Each sets the wave pacing, enemy ramp, and contact damage; hard is the original tuning, normal is the default. The choice is sent with the leaderboard submission and shown on the web leaderboard.
- **Combat**: pooled bullets with pierce, circle-overlap collisions, contact damage.
- **Leveling + upgrades** (`systems/Upgrade.java`): every few kills the world freezes and offers 3 of 7 upgrades (fire rate, damage, pierce, move/projectile speed, max HP, repair).
- **Particles** (`fx/Particles.java`): muzzle flashes, hit sparks, death bursts.
- **Audio** (`audio/Sfx.java`): SFX for firing, hits, kills, player damage, level ups, and game over. Missing files degrade to silence, never a crash.

## Leaderboard submission (HTTP)

On the game-over screen you type a pilot name and the run is POSTed to the
Operator Network (`net/LeaderboardClient.java`), which then shows your global
rank and the in-game top 5. Submission is optional and never blocks restart; if
the server is not running you get a friendly message instead of a crash.

The server URL defaults to `http://127.0.0.1:8000` (`LeaderboardClient.baseUrl`).
Start the web app first, on the matching IPv4 address, for live scores:

```
cd ../web && php -S 127.0.0.1:8000
```

Use `127.0.0.1`, not `localhost`: on Windows, `php -S localhost:8000` often
binds IPv6 (`::1`) only, while the game's HTTP client uses IPv4, which then
fails to connect. The browser still works either way at http://127.0.0.1:8000 .

## Asset attribution

All sound effects are synthesized by `tools/make_sfx.py` (Python standard
library only) into `assets/sfx/`. No third-party audio or art is used; all
other visuals are drawn in code with ShapeRenderer.

## AI use log

Assistant usage for this project is logged in [`../docs/ai-log.md`](../docs/ai-log.md),
per the course's academic-integrity rules.

## Known issues

- The leaderboard requires a local PHP server; without one, submission shows a
  friendly offline message (by design, but scores are then not recorded).

## Status

Game core complete and runnable: combat, steering AI, waves, upgrades,
particles, SFX, and HTTP leaderboard submission to the Operator Network.
Remaining polish: a balance pass.
