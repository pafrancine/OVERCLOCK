<?php
/**
 * submit.php - add a run.
 *
 * Two input paths into ONE validated endpoint:
 *   1. The manual HTML form (GET shows it, POST processes it) - graded standalone.
 *   2. The game's HTTP POST from the game-over screen.
 *
 * Server-side validation runs the same way for both. On a POST asking for JSON
 * (format=json or an Accept: application/json header), it replies
 * {status, rank}; otherwise it re-renders the form with success or errors.
 *
 * Demonstrates: $_POST/$_SERVER autoglobals, if/else, validation, file write.
 */
require __DIR__ . '/lib.php';

$errors = [];
$old = ['name' => '', 'score' => '', 'wave' => '', 'difficulty' => 'normal'];
$success = null;
$rank = null;

$wantsJson = (($_GET['format'] ?? '') === 'json')
    || (stripos($_SERVER['HTTP_ACCEPT'] ?? '', 'application/json') !== false);

if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'POST') {
    $old = array_merge($old, array_intersect_key($_POST, $old));

    $result = validate_run($_POST);
    if ($result['ok']) {
        $run = $result['run'];
        // Stamp server-side. (No Date in code under test elsewhere, but PHP is fine.)
        $run['ts'] = time();

        $scores = load_scores();
        $scores[] = $run;
        save_scores($scores);

        // Rank = position of this score on the global board (best-first).
        $ranked = sort_scores($scores, 'score', 'desc');
        foreach ($ranked as $i => $r) {
            if ($r['ts'] === $run['ts'] && strcasecmp((string)$r['name'], (string)$run['name']) === 0) {
                $rank = $i + 1;
                break;
            }
        }
        $success = "Run recorded for {$run['name']}.";

        if ($wantsJson) {
            header('Content-Type: application/json');
            echo json_encode(['status' => 'ok', 'rank' => $rank], JSON_UNESCAPED_SLASHES);
            exit;
        }
    } else {
        $errors = $result['errors'];
        if ($wantsJson) {
            header('Content-Type: application/json', true, 422);
            echo json_encode(['status' => 'error', 'errors' => $errors], JSON_UNESCAPED_SLASHES);
            exit;
        }
    }
}

$page_title = 'Submit Run';
require __DIR__ . '/header.php';
?>

<h1>Submit a Run</h1>

<?php if ($success !== null): ?>
    <div class="notice ok">
        <?= e($success) ?> Global rank: <strong>#<?= e($rank) ?></strong>.
        <a href="index.php">View leaderboard</a>.
    </div>
<?php endif; ?>

<?php if (!empty($errors)): ?>
    <div class="notice err">
        <strong>Could not save the run:</strong>
        <ul>
            <?php foreach ($errors as $msg): ?>
                <li><?= e($msg) ?></li>
            <?php endforeach; ?>
        </ul>
    </div>
<?php endif; ?>

<form class="card" method="post" action="submit.php">
    <label>Pilot name
        <input type="text" name="name" maxlength="16" value="<?= e($old['name']) ?>"
               placeholder="1 to 16 chars: A-Z 0-9 space _ -" required>
    </label>
    <label>Survived (seconds)
        <input type="number" name="score" step="0.1" min="0" value="<?= e($old['score']) ?>" required>
    </label>
    <label>Wave reached
        <input type="number" name="wave" step="1" min="0" value="<?= e($old['wave']) ?>" required>
    </label>
    <label>Difficulty
        <select name="difficulty">
            <?php foreach (ALLOWED_DIFFICULTIES as $d): ?>
                <option value="<?= e($d) ?>"<?= $old['difficulty'] === $d ? ' selected' : '' ?>><?= e($d) ?></option>
            <?php endforeach; ?>
        </select>
    </label>
    <button type="submit">transmit run</button>
</form>

<?php require __DIR__ . '/footer.php'; ?>
