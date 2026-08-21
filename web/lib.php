<?php

// ---- Configuration ---------------------------------------------------------

const SCORES_FILE = __DIR__ . '/scores.json';
const NAME_REGEX  = '/^[A-Za-z0-9 _-]{1,16}$/';
const ALLOWED_DIFFICULTIES = ['easy', 'normal', 'hard', 'meltdown'];
const MAX_SCORE = 36000;  // seconds survived; 10h ceiling guards against junk
const MAX_WAVE  = 9999;

// ---- File handling  ----------------------------------------


function load_scores(): array {
    if (!file_exists(SCORES_FILE)) {
        return [];
    }
    $handle = fopen(SCORES_FILE, 'r');
    if ($handle === false) {
        return [];
    }
    $data = '';
    if (flock($handle, LOCK_SH)) {
        while (!feof($handle)) {
            $data .= fread($handle, 8192);
        }
        flock($handle, LOCK_UN);
    }
    fclose($handle);

    $decoded = json_decode($data, true);
    return is_array($decoded) ? $decoded : [];
}


function save_scores(array $scores): bool {
    $handle = fopen(SCORES_FILE, 'c');
    if ($handle === false) {
        return false;
    }
    $ok = false;
    if (flock($handle, LOCK_EX)) {
        ftruncate($handle, 0);
        rewind($handle);
        fwrite($handle, json_encode($scores, JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES));
        fflush($handle);
        flock($handle, LOCK_UN);
        $ok = true;
    }
    fclose($handle);
    return $ok;
}

// ---- Validation -----------------------------------


function validate_run(array $input): array {
    $errors = [];

    $name = trim((string)($input['name'] ?? ''));
    if (!preg_match(NAME_REGEX, $name)) {
        $errors['name'] = 'Name must be 1 to 16 chars: letters, numbers, space, _ or -.';
    }

    $scoreRaw = $input['score'] ?? '';
    if (!is_numeric($scoreRaw)) {
        $errors['score'] = 'Score (seconds survived) must be a number.';
    } else {
        $score = (float)$scoreRaw;
        if ($score < 0 || $score > MAX_SCORE) {
            $errors['score'] = 'Score is out of the allowed range.';
        }
    }

    $waveRaw = $input['wave'] ?? '';
    if (!is_numeric($waveRaw) || (int)$waveRaw != $waveRaw) {
        $errors['wave'] = 'Wave must be a whole number.';
    } else {
        $wave = (int)$waveRaw;
        if ($wave < 0 || $wave > MAX_WAVE) {
            $errors['wave'] = 'Wave is out of the allowed range.';
        }
    }

    $difficulty = strtolower(trim((string)($input['difficulty'] ?? '')));
    if (!in_array($difficulty, ALLOWED_DIFFICULTIES, true)) {
        $errors['difficulty'] = 'Difficulty must be one of: ' . implode(', ', ALLOWED_DIFFICULTIES) . '.';
    }

    if (!empty($errors)) {
        return ['ok' => false, 'errors' => $errors, 'run' => null];
    }

    $run = [
        'name'       => $name,
        'score'      => (float)$scoreRaw,
        'wave'       => (int)$waveRaw,
        'difficulty' => $difficulty,

    ];
    return ['ok' => true, 'errors' => [], 'run' => $run];
}

// ---- Querying / aggregation ---------------------------


function sort_scores(array $scores, string $by = 'score', string $dir = 'desc'): array {
    $sorted = $scores;
    usort($sorted, function ($a, $b) use ($by) {
        switch ($by) {
            case 'name':
                return strcasecmp((string)$a['name'], (string)$b['name']);
            case 'wave':
                return ($a['wave'] ?? 0) <=> ($b['wave'] ?? 0);
            case 'score':
            default:
                return ($a['score'] ?? 0) <=> ($b['score'] ?? 0);
        }
    });
    if ($dir === 'desc') {
        $sorted = array_reverse($sorted);
    }
    return $sorted;
}


function get_player(array $scores, string $name): array {
    $runs = [];
    foreach ($scores as $run) {
        if (strcasecmp((string)$run['name'], $name) === 0) {
            $runs[] = $run;
        }
    }
    // Newest first when a timestamp exists.
    usort($runs, fn($a, $b) => ($b['ts'] ?? 0) <=> ($a['ts'] ?? 0));
    return $runs;
}


function compute_stats(array $scores): array {
    $total = count($scores);
    if ($total === 0) {
        return ['total' => 0, 'top_pilot' => '-', 'avg_wave' => 0.0, 'longest' => 0.0];
    }

    $bestByPilot = [];   // nested grouping by pilot (requirement 5)
    $waveSum = 0;
    $longest = 0.0;
    foreach ($scores as $run) {
        $pilot = (string)$run['name'];
        $score = (float)($run['score'] ?? 0);
        $waveSum += (int)($run['wave'] ?? 0);
        if ($score > $longest) {
            $longest = $score;
        }
        if (!isset($bestByPilot[$pilot]) || $score > $bestByPilot[$pilot]) {
            $bestByPilot[$pilot] = $score;
        }
    }

    arsort($bestByPilot);
    $topPilot = array_key_first($bestByPilot);

    return [
        'total'     => $total,
        'top_pilot' => $topPilot,
        'avg_wave'  => round($waveSum / $total, 1),
        'longest'   => $longest,
    ];
}

// ---- String + output helpers  ------------


function format_time($seconds): string {
    $s = (int)round((float)$seconds);
    $m = intdiv($s, 60);
    $rem = $s % 60;
    return $m . ':' . str_pad((string)$rem, 2, '0', STR_PAD_LEFT);
}


function e($value): string {
    return htmlspecialchars((string)$value, ENT_QUOTES, 'UTF-8');
}
