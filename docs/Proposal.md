# Project Proposal: OVERCLOCK

*Combined final for CGM 328 (Java and LibGDX game) and CIS 333 (PHP web companion), approved by the instructor.*

**Courses:** CGM 328 and CIS 333 | **Author:** [Your Name] | **Date:** June 23, 2026
**Stack:** Java + LibGDX (game) and PHP (web) | **Repository:** github.com/[github-username]/overclock

---

## 1. Game Concept and Core Mechanic

**OVERCLOCK** is a top-down arena survival game. You play a maintenance drone trapped in a derelict space station whose core is overheating. Corrupted bots pour in from the edges in escalating waves, and your job is simple: survive as long as you can while the station overclocks itself toward meltdown. The overclock framing gives the difficulty ramp an in-fiction reason to exist, so the longer you last, the faster and deadlier everything gets.

**Core mechanic:** twin-stick movement and combat. The player moves with WASD and aims and fires toward the mouse (auto-fire keeps it readable). Enemies do not shoot; they swarm, closing on the player and dealing contact damage, so the moment-to-moment game is about positioning, kiting, and crowd management. Every few kills the player levels up and chooses one of three upgrades (faster fire, pierce, move speed, and so on), which creates the short-term goals and build variety that drive the next run.

**Player fantasy:** outnumbered but outmaneuvering, with the satisfaction of carving lanes through a swarm and watching your build snowball.

## 2. Target Platforms and Scope Justification

**Required:** Desktop (Windows, macOS, and Linux) via the LibGDX lwjgl3 launcher. **Stretch and bonus:** an Android build, attempted only after the desktop game is stable. The CIS 333 component, a PHP web companion described in Section 3, runs in a browser and is graded as a standalone web application. The desktop game and the web app each meet their own course's requirements independently.

**Scope justification:** The game is deliberately an endless game with a difficulty ramp (explicitly allowed by the brief) rather than an authored campaign. That choice removes the single biggest time sink for a small team, level design, and concentrates effort on feel and systems. A run lasts 5 to 10 minutes, matching the target play length, and the entire game is 2D sprite rendering, so frame-rate on a lab laptop is a non-issue. The two hardest CGM rubric requirements are satisfied by the core design rather than by bolted-on extras:

- **Course-tech feature:** particle systems (hit sparks, death bursts, muzzle flashes) using the LibGDX particle editor.
- **In-game AI system:** steering behaviors (hand-rolled seek and separation, with flee on one enemy type), plus wave scaling as dynamic difficulty adjustment.

## 3. CIS 333 Integration: The Operator Network (PHP Web App)

This project is a combined final for two courses, approved by the instructor. The CIS 333 deliverable is the **Operator Network**, a standalone PHP web application that acts as the game's online leaderboard and pilot portal. The two programs are separate and each satisfies its own rubric on its own; they share a single JSON data file as the integration seam.

**Data flow:**

- When a run ends, OVERCLOCK sends the result (pilot name, time survived, wave reached, difficulty) to a PHP endpoint over HTTP using Gdx.net.HttpRequest.
- PHP validates the submission and appends it to a JSON file.
- The website displays the global leaderboard, per-pilot run history, and aggregate stats in the browser.
- The game can also fetch the top ten back to show an in-game leaderboard.

**Standalone grading:** the PHP app runs on its own with `php -S localhost:8000`. A manual submit form plus seeded data let it be tested and graded without the game; the game's HTTP submission is simply a second input path into the same validated endpoint. The table below maps the app to every CIS 333 core requirement.

| PHP Core Requirement | How the Operator Network Covers It |
|---|---|
| Multiple pages or states | index.php (global board), player.php (pilot history), submit.php (entry form), and stats.php (aggregates), each with success and error states. Routing via query parameters. |
| User input and validation | A submit-a-run form plus a search box. Validate the name with a regex, score and wave as numbers in range, and difficulty from an allowed set. Show error messages and repopulate the form. |
| Control structures | switch for view routing, if and else for validation, and foreach and for to render the board and history. |
| Functions | load_scores, save_scores, validate_run, sort_scores, get_player, compute_stats, format_time, and an output-escaping helper. |
| Arrays | Scores stored as an array of associative arrays, with nested grouping by pilot. |
| File handling | Read and write scores.json with json_decode and json_encode using file locking, so state persists across requests. |
| Output and presentation | PHP-generated HTML with a dark neon CSS theme matched to the game. |

The name regex, time formatting, and case-insensitive name matching also cover the regular-expression and string-handling outcomes, and `$_GET`, `$_POST`, and `$_SERVER` cover the autoglobals outcome.

## 4. Planned AI Tools and Intended Use

The project will use AI tools in at least four of the brief's areas across both courses. All output is reviewed, tested, and explainable per the academic-integrity rules.

| Area | Tool(s) | Intended Use |
|---|---|---|
| Ideation | Claude (Claude Code) | Concept selection, mechanic and theme mashups, and scoping the combined final against both rubrics. |
| Planning | Claude | Milestone breakdown, risk list, playtest plan, scope-cut decisions, and the plan for satisfying CIS 333 within the game. |
| Coding | Claude / Gemini in Android Studio | Boilerplate (game screen and state flow, PHP page scaffolding), debugging help, refactors, documentation, and the PHP validation and HTTP-contract logic. All generated code is reviewed and must be explainable in the demo. |
| Asset generation | ChatGPT/DALL-E or similar; freesound.org for SFX | Concept art and UI mockups, placeholder and iterated sprites, and SFX sourcing. All properly licensed and attributed. |
| Testing | Claude | Edge-case checklist, input-validation cases for the PHP forms, bug triage, and playtest survey drafting. |

## 5. Team Members, Roles, and Responsibilities

*Solo project. The roles below are the functional responsibilities I will own across the build. If your team has 2 to 4 people, assign one person as lead per row.*

| Role | Responsibilities | Owner |
|---|---|---|
| Gameplay / Systems | Player controller, combat, wave spawner, upgrade system | [Your Name] |
| AI Programming | Steering behaviors, enemy archetypes, difficulty scaling | [Your Name] |
| Web / Backend (PHP) | Operator Network leaderboard, form validation, JSON persistence, HTTP endpoint | [Your Name] |
| Art / UX | Sprites, UI screens, particles, visual identity (game and web) | [Your Name] |
| Audio | SFX sourcing and integration | [Your Name] |
| Production | Repo hygiene, issue tracker, AI log, reports, build and release | [Your Name] |

## 6. Initial Timeline and Milestones

Aligned to the syllabus checkpoints, with a front-loaded core-build sprint so the game is finishable early. The PHP companion follows the game core, since it only needs the game-over screen to send one HTTP request.

| Milestone | Target | Deliverable |
|---|---|---|
| Week 5: Proposal | This document | Concept, repo setup, AI log started, and pitch (covers both courses). |
| Game core sprint (Days 1 to 7) | Ongoing | Screen flow, then enemy seek and collision, then combat and upgrades, then particles and SFX, then all screens and restart, then a balance pass. |
| Operator Network (Days 8 to 9) | After core | PHP leaderboard pages, form validation, JSON persistence, and the game's HTTP score submission. |
| Week 10: Prototype | Core mechanic working | Playable build with placeholder art; PHP leaderboard accepting and displaying scores; one-page status update. |
| Week 13: Production checkpoint | Polished build | Upgrades and enemy variety, audio, themed leaderboard UI, playtest plan, and updated issue tracker and AI log. |
| Week 14: Final and showcase | Ship | Desktop release, runnable PHP app, demo, final reports for both courses, and a tagged repo. |

**Top risks:** (1) over-scoping enemy variety, mitigated by shipping with 2 to 3 archetypes and adding more only if time allows; (2) game feel falling flat, mitigated by prioritizing particles, screen shake, and SFX early; (3) integration coupling, mitigated by keeping the two apps independent and testing the PHP app standalone before wiring the game's HTTP call.

## 7. Repository Setup

- **Repository:** overclock (public), with all team members as collaborators. Two top-level folders keep each course's project self-contained: /game (Java and LibGDX) and /web (PHP Operator Network).
- **README files:** a root README describing the combined project, plus /game and /web READMEs with build and run steps (`./gradlew lwjgl3:run` for the game, `php -S localhost:8000` for the web app) and the PHP concepts used.
- **Issue tracker:** GitHub Issues with labels feature, bug, polish, ai-system, course-tech, and php. Seeded issues include the game systems plus Leaderboard pages, Submit and validate form, JSON persistence, and Game HTTP submission.
- **Initial commit:** generated LibGDX project under /game, a PHP app skeleton with scores.json under /web, .gitignore, the READMEs, and docs/ai-log.md.

## 8. AI Log: Initial Entries

| Date | Tool | Purpose | Prompt Summary | Used? | Changed / Validated | Link |
|---|---|---|---|---|---|---|
| 2026-06-23 | Claude (Claude Code) | Ideation | Recommend a 1-week-scoped LibGDX game that satisfies the rubric's course-tech and in-game-AI requirements | Partial | Compared 5 concepts; chose Arena Survivor for fit and scope; confirmed steering = AI and particles = course-tech against the rubric | [commit] |
| 2026-06-23 | Claude (Claude Code) | Planning | Draft the project proposal: concept, scope justification, roles, milestone timeline, repo structure, AI log | Partial | Reviewed and edited; aligned timeline to syllabus weeks; added risk list; filled in personal and team details | [commit] |
| 2026-06-23 | Claude (Claude Code) | Planning | Design how to satisfy the CIS 333 PHP final within OVERCLOCK without coupling the two course rubrics | Partial | Adopted the Operator Network leaderboard as the PHP app; mapped all seven PHP core requirements; defined scores.json as the shared seam | [commit] |
