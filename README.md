# OVERCLOCK

A combined final project for two courses, approved by the instructor. One repo, two self-contained deliverables, each graded independently against its own rubric.

| Folder | Course | Deliverable | Stack |
|---|---|---|---|
| [`/game`](game/) | CGM 328 | OVERCLOCK, a top-down arena survival game | Java + LibGDX (desktop) |
| [`/web`](web/) | CIS 333 | Operator Network, the game's online leaderboard | PHP (no database, JSON-backed) |

## The concept

You are a maintenance drone in a derelict space station. Corrupted bots swarm in escalating waves while the station overclocks toward meltdown. Twin-stick survival: move with WASD, auto-fire toward the mouse, level up every few kills and pick one of three upgrades. A run lasts about 5 to 10 minutes.

The Operator Network is a separate PHP web app that stores and displays run results. The two programs are independent: the website is graded on its own with seeded data and a manual submit form. The game posting a score is just a second input path into the same validated endpoint.

## Quick start

**Game (CGM 328):**
```
cd game
./gradlew lwjgl3:run        # Windows: gradlew.bat lwjgl3:run
```

**Web app (CIS 333):**
```
cd web
php -S localhost:8000
# open http://localhost:8000/index.php
```

See [`game/README.md`](game/README.md) and [`web/README.md`](web/README.md) for details.

## The integration seam

On game over, OVERCLOCK posts the run (name, score, wave, difficulty) to `web/submit.php` over HTTP. PHP validates server-side, appends to `scores.json`, and returns `{status, rank}`. The game can also GET `index.php?format=json` for the top 10. The shared `scores.json` is the only coupling between the two apps.

## Repository layout

```
OVERCLOCK/
├── docs/            Proposal.md, ai-log.md (required AI-use log)
├── game/            CGM 328 - LibGDX desktop game
└── web/             CIS 333 - PHP Operator Network
```

## Build workflow

Each feature or phase is built on its own branch and merged into `main` with a no-fast-forward merge, so history shows each phase as a distinct unit. Commit summaries are plain English sentences.

## Splitting into two repos

Each course folder is self-contained and carries its own README and `.gitignore`:

- **`web/`** runs entirely on its own (see its README). Copy the folder into the PHP project repo as-is; nothing in it references the game or any file outside `web/`.
- **`game/`** builds and runs on its own via the Gradle wrapper. If split out, copy `docs/` along with it so the AI log and proposal travel with the game deliverable.

The only runtime link between the two is the HTTP contract (`submit.php` / `index.php?format=json`), and the game degrades gracefully when no server is running.

## AI use

Both courses require an AI-use log. It lives at [`docs/ai-log.md`](docs/ai-log.md) and is updated as work proceeds, per the rule in `.idea/AGENTS.md`.
