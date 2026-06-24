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

## Controls (current scaffold)

| Screen | Keys |
|---|---|
| Title | `ENTER` start, `I` instructions, `C` credits, `ESC` quit |
| Gameplay | `WASD` move + mouse aim (coming next phase). `K` simulate death, `ESC` abort |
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

## Status

Scaffold stage: full screen/state flow is implemented and runnable. Gameplay systems (player controller, wave spawner, steering AI, combat, particles, upgrades) are built next on `feat/game-core`.
