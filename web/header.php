<?php
/**
 * Shared page chrome (open). Pages set $page_title before including this.
 * Demonstrates includes + PHP-generated HTML (requirement 7).
 */
$page_title = $page_title ?? 'Operator Network';
$nav = [
    'index.php'  => 'Leaderboard',
    'submit.php' => 'Submit Run',
    'stats.php'  => 'Stats',
];
$current = basename($_SERVER['PHP_SELF'] ?? 'index.php');
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><?= e($page_title) ?> // OVERCLOCK</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<header class="topbar">
    <a class="brand" href="index.php">OVERCLOCK<span>// operator network</span></a>
    <nav>
        <?php foreach ($nav as $href => $label): ?>
            <a href="<?= e($href) ?>"<?= $current === $href ? ' class="active"' : '' ?>><?= e($label) ?></a>
        <?php endforeach; ?>
    </nav>
</header>
<main class="wrap">
