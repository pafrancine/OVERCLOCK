<?php
/**
 * index.php - global leaderboard.
 * Features: sortable columns, name search, difficulty filter.
 * Also serves the game: index.php?format=json returns the top 10 as JSON.
 *
 * Demonstrates: autoglobals ($_GET, $_SERVER), control structures (switch,
 * foreach, if/else), arrays, functions.
 */
require __DIR__ . '/lib.php';

$scores = load_scores();

// --- Read filters from the query string ($_GET) ---
$search     = trim((string)($_GET['q'] ?? ''));
$difficulty = strtolower(trim((string)($_GET['difficulty'] ?? '')));
$sort       = (string)($_GET['sort'] ?? 'score');
$dir        = (string)($_GET['dir'] ?? 'desc');

// Whitelist the sort key (switch = control structure requirement).
switch ($sort) {
    case 'name':
    case 'wave':
    case 'score':
        break;
    default:
        $sort = 'score';
}

// --- Apply difficulty filter ---
$rows = [];
foreach ($scores as $run) {
    if ($difficulty !== '' && strtolower((string)$run['difficulty']) !== $difficulty) {
        continue;
    }
    if ($search !== '' && stripos((string)$run['name'], $search) === false) {
        continue;
    }
    $rows[] = $run;
}

$rows = sort_scores($rows, $sort, $dir);

// --- JSON endpoint for the game (top 10) ---
if (($_GET['format'] ?? '') === 'json') {
    header('Content-Type: application/json');
    $top = array_slice(sort_scores($scores, 'score', 'desc'), 0, 10);
    echo json_encode(['status' => 'ok', 'top' => $top], JSON_UNESCAPED_SLASHES);
    exit;
}

$page_title = 'Leaderboard';
require __DIR__ . '/header.php';
?>

<h1>Global Leaderboard</h1>

<form class="filters" method="get" action="index.php">
    <input type="text" name="q" placeholder="search pilot" value="<?= e($search) ?>">
    <select name="difficulty">
        <option value="">all difficulties</option>
        <?php foreach (ALLOWED_DIFFICULTIES as $d): ?>
            <option value="<?= e($d) ?>"<?= $difficulty === $d ? ' selected' : '' ?>><?= e($d) ?></option>
        <?php endforeach; ?>
    </select>
    <input type="hidden" name="sort" value="<?= e($sort) ?>">
    <input type="hidden" name="dir" value="<?= e($dir) ?>">
    <button type="submit">filter</button>
    <a class="ghost" href="index.php">reset</a>
</form>

<?php
// Helper to build a sortable column header link that toggles direction.
function sort_link(string $key, string $label, string $sort, string $dir, string $q, string $difficulty): string {
    $nextDir = ($sort === $key && $dir === 'desc') ? 'asc' : 'desc';
    $arrow = $sort === $key ? ($dir === 'desc' ? ' ▼' : ' ▲') : '';
    $href = 'index.php?sort=' . urlencode($key) . '&dir=' . urlencode($nextDir)
          . '&q=' . urlencode($q) . '&difficulty=' . urlencode($difficulty);
    return '<a href="' . e($href) . '">' . e($label) . $arrow . '</a>';
}
?>

<?php if (empty($rows)): ?>
    <p class="empty">No runs match. <a href="index.php">Clear filters</a> or <a href="submit.php">submit a run</a>.</p>
<?php else: ?>
    <table class="board">
        <thead>
            <tr>
                <th>#</th>
                <th><?= sort_link('name', 'Pilot', $sort, $dir, $search, $difficulty) ?></th>
                <th><?= sort_link('score', 'Survived', $sort, $dir, $search, $difficulty) ?></th>
                <th><?= sort_link('wave', 'Wave', $sort, $dir, $search, $difficulty) ?></th>
                <th>Difficulty</th>
            </tr>
        </thead>
        <tbody>
        <?php foreach ($rows as $i => $run): ?>
            <tr>
                <td class="rank"><?= $i + 1 ?></td>
                <td><a href="player.php?name=<?= urlencode((string)$run['name']) ?>"><?= e($run['name']) ?></a></td>
                <td><?= e(format_time($run['score'])) ?></td>
                <td><?= e($run['wave']) ?></td>
                <td><span class="tag tag-<?= e($run['difficulty']) ?>"><?= e($run['difficulty']) ?></span></td>
            </tr>
        <?php endforeach; ?>
        </tbody>
    </table>
<?php endif; ?>

<?php require __DIR__ . '/footer.php'; ?>
