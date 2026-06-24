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
# output: lwjgl3/build/libs/OVERCLOCK-1.0.0.jar
java -jar lwjgl3/build/libs/OVERCLOCK-1.0.0.jar
```

## Controls

| Screen | Keys |
|---|---|
| Title | `ENTER` start, `I` instructions, `C` credits, `ESC` quit |
| Gameplay | `WASD` move, mouse to aim (auto-fire). `ESC` abort to title |
| Level up | `1` / `2` / `3` to pick an upgrade |
| Game over | `R` run again, `T` title |

## Project structure

```
game/
├── core/    platform-agnostic game code
│   └── src/main/java/com/overclock/game/
│       ├── OverclockGame.java        Game subclass, shared resources, RunResult
│       └── screens/                  Title, Instructions, Game, GameOver, Credits
├── lwjgl3/  desktop launcher (Lwjgl3Launcher.java)
└── assets/  sprites, particle effects, SFX (working dir at runtime)
```

## Rubric mapping (planned)

- **Complete game loop:** title + instructions, gameplay with a clear objective, game over / victory, restart path. Screen flow is wired now; gameplay lands in the game-core phase.
- **Course-tech feature:** particle systems (hit sparks, death bursts, muzzle flashes) via the LibGDX particle editor.
- **In-game AI:** hand-rolled steering (seek + separation, flee on one enemy type) plus wave scaling as dynamic difficulty. Explainable, no black box.
- **Audio + credits + smooth performance:** SFX, a credits screen (present), 60 FPS 2D rendering.

## Gameplay systems (implemented)

- **Player** (`entities/Player.java`): WASD movement clamped to the arena, mouse aim, auto-fire on a cooldown, i-frames on hit.
- **Enemies + steering AI** (`entities/Enemy.java`, `systems/Steering.java`): three archetypes built from hand-rolled seek + separation. GRUNT (chaser), SWARM (fast, heavy separation), WISP (the flee type: hovers at mid-range, flees when cornered). No pathfinding library.
- **Wave spawner + overclock ramp** (`systems/WaveManager.java`): the dynamic difficulty. Spawn rate, enemy stats, and the type mix all scale off a single run clock. Pooled enemies, hard cap for stable frame time.
- **Combat**: pooled bullets with pierce, circle-overlap collisions, contact damage.
- **Leveling + upgrades** (`systems/Upgrade.java`): every few kills the world freezes and offers 3 of 7 upgrades (fire rate, damage, pierce, move/projectile speed, max HP, repair).
- **Particles** (`fx/Particles.java`): muzzle flashes, hit sparks, death bursts.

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

## Status

Game core complete and runnable, with HTTP leaderboard submission wired to the
Operator Network. Next: audio (SFX) and swapping the hand-rolled particles for
LibGDX particle-editor effects (course-tech polish), plus a balance pass.
