<?php
/**
 * player.php?name=X - per-pilot run history.
 *
 * Demonstrates: $_GET, case-insensitive name matching (get_player), per-pilot
 * aggregation, foreach rendering, and an error state for an unknown pilot.
 */
require __DIR__ . '/lib.php';

$name = trim((string)($_GET['name'] ?? ''));
$scores = load_scores();
$runs = $name === '' ? [] : get_player($scores, $name);

// Per-pilot best line, derived from this pilot's runs.
$best = 0.0;
$bestWave = 0;
foreach ($runs as $r) {
    if ((float)$r['score'] > $best) {
        $best = (float)$r['score'];
    }
    if ((int)$r['wave'] > $bestWave) {
        $bestWave = (int)$r['wave'];
    }
}

$page_title = 'Pilot ' . $name;
require __DIR__ . '/header.php';
?>

<p class="crumb"><a href="index.php">&larr; leaderboard</a></p>

<?php if ($name === ''): ?>
    <h1>Pilot Portal</h1>
    <p class="empty">No pilot specified. Pick one from the <a href="index.php">leaderboard</a>.</p>
<?php elseif (empty($runs)): ?>
    <h1>Pilot: <?= e($name) ?></h1>
    <p class="empty">No runs found for that pilot. Names are matched case-insensitively.</p>
<?php else: ?>
    <h1>Pilot: <?= e($runs[0]['name']) ?></h1>
    <div class="statline">
        <span><strong><?= count($runs) ?></strong> runs</span>
        <span>best <strong><?= e(format_time($best)) ?></strong></span>
        <span>deepest wave <strong><?= e($bestWave) ?></strong></span>
    </div>

    <table class="board">
        <thead>
            <tr><th>#</th><th>Survived</th><th>Wave</th><th>Difficulty</th></tr>
        </thead>
        <tbody>
        <?php foreach ($runs as $i => $run): ?>
            <tr>
                <td class="rank"><?= $i + 1 ?></td>
                <td><?= e(format_time($run['score'])) ?></td>
                <td><?= e($run['wave']) ?></td>
                <td><span class="tag tag-<?= e($run['difficulty']) ?>"><?= e($run['difficulty']) ?></span></td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php endif; ?>

<?php require __DIR__ . '/footer.php'; ?>
