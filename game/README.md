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

## Status

Game core complete and runnable. Next: audio (SFX), swapping the hand-rolled particles for LibGDX particle-editor effects (course-tech polish), then the HTTP score submission to the Operator Network.
