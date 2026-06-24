# AI-Use Log

Required by both courses. Every assistant interaction that produces or changes work is logged below. All output is reviewed, tested, and must be explainable in the demo, per the academic-integrity rules. Append new rows as work proceeds (see `.idea/AGENTS.md`).

| Date | Tool | Purpose | Prompt Summary | Output Used? (Yes/No/Partial) | What You Changed/Validated | Link (PR/commit/asset) |
|---|---|---|---|---|---|---|
| 2026-06-23 | Claude (Claude Code) | Ideation | Recommend a 1-week-scoped LibGDX game that satisfies the rubric's course-tech and in-game-AI requirements | Partial | Compared 5 concepts; chose Arena Survivor for fit and scope; confirmed steering = AI and particles = course-tech against the rubric | [Insert PR/Commit Link] |
| 2026-06-23 | Claude (Claude Code) | Planning | Draft the project proposal: concept, scope justification, roles, milestone timeline, repo structure, AI log | Partial | Reviewed and edited; aligned timeline to syllabus weeks; added risk list; filled in personal and team details | [Insert PR/Commit Link] |
| 2026-06-23 | Claude (Claude Code) | Planning | Design how to satisfy the CIS 333 PHP final within OVERCLOCK without coupling the two course rubrics | Partial | Adopted the Operator Network leaderboard as the PHP app; mapped all seven PHP core requirements; defined scores.json as the shared seam | [Insert PR/Commit Link] |
| 2026-06-23 | Claude (Claude Code) | Repo Scaffold | Scaffold the combined repo: LibGDX desktop project with screen flow, PHP Operator Network skeleton, READMEs, .gitignore, AI log | Yes | Generated Gradle build (core + lwjgl3, JDK 17, gdx 1.13.1) and 5 screens (Title, Instructions, Game, GameOver, Credits) with full state flow; implemented lib.php (8 functions, validation, JSON file locking) and index/submit/player/stats pages with dark-neon CSS; seeded scores.json; wrote root + per-folder READMEs. Validate by running ./gradlew lwjgl3:run and php -S localhost:8000 | [Insert PR/Commit Link] |
