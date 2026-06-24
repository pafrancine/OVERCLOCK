<?php
/**
 * stats.php - leaderboard aggregates.
 * Total runs, top pilot, average wave, longest survival, plus a per-difficulty
 * breakdown built with nested grouping.
 *
 * Demonstrates: functions (compute_stats), arrays / nested grouping, for/foreach.
 */
require __DIR__ . '/lib.php';

$scores = load_scores();
$stats = compute_stats($scores);

// Nested grouping by difficulty (requirement 5): count + best per bucket.
$byDifficulty = [];
foreach (ALLOWED_DIFFICULTIES as $d) {
    $byDifficulty[$d] = ['count' => 0, 'best' => 0.0];
}
foreach ($scores as $run) {
    $d = strtolower((string)$run['difficulty']);
    if (!isset($byDifficulty[$d])) {
        $byDifficulty[$d] = ['count' => 0, 'best' => 0.0];
    }
    $byDifficulty[$d]['count']++;
    if ((float)$run['score'] > $byDifficulty[$d]['best']) {
        $byDifficulty[$d]['best'] = (float)$run['score'];
    }
}

$page_title = 'Stats';
require __DIR__ . '/header.php';
?>

<h1>Network Stats</h1>

<div class="cards">
    <div class="stat"><span class="num"><?= e($stats['total']) ?></span><span class="cap">total runs</span></div>
    <div class="stat"><span class="num"><?= e($stats['top_pilot']) ?></span><span class="cap">top pilot</span></div>
    <div class="stat"><span class="num"><?= e($stats['avg_wave']) ?></span><span class="cap">avg wave</span></div>
    <div class="stat"><span class="num"><?= e(format_time($stats['longest'])) ?></span><span class="cap">longest survival</span></div>
</div>

<h2>By difficulty</h2>
<table class="board">
    <thead><tr><th>Difficulty</th><th>Runs</th><th>Best survival</th></tr></thead>
    <tbody>
    <?php foreach ($byDifficulty as $d => $info): ?>
        <tr>
            <td><span class="tag tag-<?= e($d) ?>"><?= e($d) ?></span></td>
            <td><?= e($info['count']) ?></td>
            <td><?= e(format_time($info['best'])) ?></td>
        </tr>
    <?php endforeach; ?>
    </tbody>
</table>

<?php require __DIR__ . '/footer.php'; ?>
