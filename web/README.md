# Operator Network (CIS 333)

The PHP web companion for OVERCLOCK: a global leaderboard and pilot portal. No database; all state persists to `scores.json`. Runs standalone and is graded standalone with seeded data plus the manual submit form. No Java required.

## Run it

```
cd web
php -S localhost:8000
```

Then open http://localhost:8000/index.php

Requires PHP 7.4 or newer (8.x recommended). No extensions beyond the defaults.

## Pages

| Page | What it does |
|---|---|
| `index.php` | Global leaderboard. Sortable columns, name search, difficulty filter. `?format=json` returns the top 10 for the game. |
| `submit.php` | Add a run. Manual HTML form (graded standalone) and the HTTP endpoint the game posts to. Server-side validation, repopulates on error. |
| `player.php?name=X` | Per-pilot run history, case-insensitive name match. |
| `stats.php` | Aggregates: total runs, top pilot, average wave, longest survival, per-difficulty breakdown. |

## CIS 333 core requirements (where each is met)

| # | Requirement | Where |
|---|---|---|
| 1 | Multiple pages / states | the four pages above, each with success/error states; routing via `$_GET` query params |
| 2 | User input + validation | `submit.php` form + `index.php` search; `validate_run()` in `lib.php` |
| 3 | Control structures | `switch` (sort routing in `index.php`), `if/else` (validation), `for`/`foreach` (rendering) |
| 4 | Functions | `lib.php`: `load_scores`, `save_scores`, `validate_run`, `sort_scores`, `get_player`, `compute_stats`, `format_time`, `e` (escape) |
| 5 | Arrays | runs are an array of associative arrays; nested grouping by pilot/difficulty in `compute_stats` and `stats.php` |
| 6 | File handling | `load_scores` / `save_scores` use `json_decode`/`json_encode` with `flock` (`LOCK_SH` read, `LOCK_EX` write) |
| 7 | Output / presentation | PHP-generated HTML + dark neon theme in `style.css`, matched to the game |

Also demonstrated: **regex** (name validation, `^[A-Za-z0-9 _-]{1,16}$`), **string handling** (`format_time`, case-insensitive matching with `strcasecmp`/`stripos`), and **autoglobals** (`$_GET`, `$_POST`, `$_SERVER`).

## Optional / extra-credit features

Beyond the core requirements, the app implements:

- **Sorting**: leaderboard columns (pilot, survived, wave) are clickable and toggle ascending/descending.
- **Filtering and search**: filter runs by difficulty and search pilots by partial name, combinable with sorting.
- **Multiple views of the data**: a per-pilot history page (`player.php`) and an aggregates page (`stats.php`) on top of the main board.
- **A second input path**: the OVERCLOCK game POSTs finished runs into the same validated `submit.php` endpoint, which answers in JSON (`?format=json` or an `Accept: application/json` header) with the submitted run's global rank. The site is fully usable without the game.
- **Error-state polish**: invalid submissions return per-field messages and repopulate the form; unknown pilots and empty filter results get friendly empty states.

## Demonstration (screenshots)

All pages and states are captured in [`screenshots/`](screenshots/), and
[`Demonstration.docx`](Demonstration.docx) presents the same captures with a
written walkthrough of each screen and the course concepts it demonstrates.

| File | Shows |
|---|---|
| `01-leaderboard.png` | Global leaderboard, default sort, difficulty tags |
| `02-leaderboard-filtered.png` | Search "nova" + difficulty filter + wave sort combined |
| `03-submit-form.png` | The submit-a-run form |
| `04-submit-success.png` | Successful submission: confirmation notice + global rank |
| `05-submit-errors.png` | Validation failure: per-field errors, form repopulated |
| `06-player.png` | Per-pilot history with best-run summary line |
| `07-stats.png` | Aggregates + per-difficulty breakdown |

## Validation rules

- `name`: regex `^[A-Za-z0-9 _-]{1,16}$`
- `score`: numeric, 0 to 36000 (seconds survived)
- `wave`: whole number, 0 to 9999
- `difficulty`: one of `easy`, `normal`, `hard`, `meltdown`

## The HTTP contract (for the game)

`POST submit.php` form-encoded fields `name`, `score`, `wave`, `difficulty`. With `?format=json` (or an `Accept: application/json` header) it replies `{ "status": "ok", "rank": N }` on success, or HTTP 422 with `{ "status": "error", "errors": {...} }` on failure. `GET index.php?format=json` returns `{ "status": "ok", "top": [...] }`.

## Files

```
web/
├── lib.php       shared functions, validation rules, file I/O
├── header.php    shared page chrome (open) + nav
├── footer.php    shared page chrome (close)
├── index.php     leaderboard + JSON endpoint
├── submit.php    submit form + POST endpoint
├── player.php    pilot history
├── stats.php     aggregates
├── scores.json   seeded sample data
├── style.css     dark neon theme
├── screenshots/  demonstration captures of every page and state
└── Demonstration.docx   the captures with written walkthroughs (submission artifact)
```

## Standalone / portability

This folder is fully self-contained: every include uses `__DIR__`-relative
paths, the only state is `scores.json` in this same folder, and nothing here
references the game or any file outside `web/`. Copying the `web/` folder into
its own repository (or any PHP-capable host) is all that is needed to run it.
