package com.overclock.game.net;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;

/**
 * Dev-build convenience: starts the Operator Network (the CIS 333 PHP app) for
 * you when the game launches, so score tracking works without a second terminal.
 *
 * This is a development aid, not part of the game. It is deliberately timid:
 *
 *   1. If something is already listening on the leaderboard port, it does
 *      nothing and reuses that server (so `php -S 127.0.0.1:8000` still wins).
 *   2. If `php` is not on the PATH, or the /web folder cannot be found, it
 *      gives up quietly and the game runs exactly as before -- the leaderboard
 *      then reports "could not reach the Operator Network", same as always.
 *   3. It never blocks the render thread and never throws into the game.
 *
 * Disable it with {@code -Doverclock.devserver=false}. Point it at a specific
 * web folder with {@code -Doverclock.web=/path/to/web}.
 *
 * The host and port are read from {@link LeaderboardClient#baseUrl} so the
 * client and the server it starts cannot drift apart.
 */
public final class DevServer {

    /** How the last start attempt went. Shown on the title screen. */
    public enum Status { DISABLED, ALREADY_RUNNING, STARTED, NO_PHP, NO_WEB_DIR, FAILED }

    private static Status status = Status.DISABLED;
    private static Process process;
    private static File webDir;

    private DevServer() {}

    public static Status status() {
        return status;
    }

    /** One-line summary for the title screen. */
    public static String statusLine() {
        switch (status) {
            case STARTED:         return "operator network: started on " + LeaderboardClient.baseUrl;
            case ALREADY_RUNNING: return "operator network: online at " + LeaderboardClient.baseUrl;
            case NO_PHP:          return "operator network: offline (php not found on PATH)";
            case NO_WEB_DIR:      return "operator network: offline (web folder not found)";
            case FAILED:          return "operator network: offline (failed to start)";
            case DISABLED:
            default:              return "operator network: offline";
        }
    }

    /**
     * Starts the PHP dev server if one is not already up. Safe to call once at
     * startup from the desktop launcher; returns immediately either way.
     */
    public static synchronized Status startIfNeeded() {
        if (!Boolean.parseBoolean(System.getProperty("overclock.devserver", "true"))) {
            return status = Status.DISABLED;
        }

        String host = host();
        int port = port();

        if (isListening(host, port, 250)) {
            log("Operator Network already running at " + LeaderboardClient.baseUrl + " - reusing it.");
            return status = Status.ALREADY_RUNNING;
        }

        webDir = findWebDir();
        if (webDir == null) {
            log("Could not find the /web folder; leaderboard will be offline. "
                    + "Set -Doverclock.web=<path> to point at it.");
            return status = Status.NO_WEB_DIR;
        }

        String php = findPhp();
        if (php == null) {
            log("php was not found on the PATH; leaderboard will be offline. "
                    + "Install PHP or start it yourself: php -S " + host + ":" + port);
            return status = Status.NO_PHP;
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    php, "-S", host + ":" + port, "-t", webDir.getAbsolutePath());
            pb.directory(webDir);
            // Discard PHP's request log. Draining matters: an un-read pipe fills
            // up and would eventually block the server mid-request.
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            process = pb.start();
        } catch (IOException e) {
            log("Could not start php: " + e.getMessage());
            return status = Status.FAILED;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(DevServer::stop, "devserver-shutdown"));

        // Confirm it actually came up, off the render thread so startup never stalls.
        Thread probe = new Thread(() -> {
            for (int i = 0; i < 30 && process.isAlive(); i++) {
                if (isListening(host, port, 200)) {
                    log("Operator Network started at " + LeaderboardClient.baseUrl
                            + "  (serving " + webDir.getAbsolutePath() + ")");
                    return;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            log("php started but never began listening on " + host + ":" + port + ".");
        }, "devserver-probe");
        probe.setDaemon(true);
        probe.start();

        return status = Status.STARTED;
    }

    /** Stops the server we started. Does nothing if we did not start one. */
    public static synchronized void stop() {
        if (process != null && process.isAlive()) {
            process.destroy();
            try {
                if (!process.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
            }
        }
        process = null;
    }

    // ---- helpers -----------------------------------------------------------

    private static boolean isListening(String host, int port, int timeoutMs) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host, port), timeoutMs);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Looks for the PHP app next to wherever we are running from. Covers being
     * run by Gradle (working dir game/assets), from the repo root, and from a
     * jar in dist/ or game/lwjgl3/build/libs/.
     */
    private static File findWebDir() {
        String override = System.getProperty("overclock.web");
        if (override != null && isWebDir(new File(override))) {
            return new File(override);
        }

        File cwd = new File("").getAbsoluteFile();
        File jarDir = jarDir();

        File[] roots = { cwd, jarDir };
        for (File root : roots) {
            File dir = root;
            // Walk up a few levels looking for a sibling "web" folder.
            for (int i = 0; i < 5 && dir != null; i++) {
                File candidate = new File(dir, "web");
                if (isWebDir(candidate)) return candidate;
                dir = dir.getParentFile();
            }
        }
        return null;
    }

    /** A folder only counts if it actually holds the Operator Network. */
    private static boolean isWebDir(File dir) {
        return dir != null && dir.isDirectory()
                && new File(dir, "index.php").isFile()
                && new File(dir, "submit.php").isFile();
    }

    /** Directory containing the running jar, or null when running from classes. */
    private static File jarDir() {
        try {
            URI uri = DevServer.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI();
            File f = new File(uri);
            return f.isDirectory() ? f : f.getParentFile();
        } catch (Exception e) {
            return null;
        }
    }

    /** Resolves a usable php executable, or null. */
    private static String findPhp() {
        String override = System.getProperty("overclock.php");
        if (override != null) return runsOk(override) ? override : null;
        for (String candidate : new String[] { "php", "php.exe" }) {
            if (runsOk(candidate)) return candidate;
        }
        return null;
    }

    /** True if `<php> -v` starts and exits cleanly, i.e. PHP is really there. */
    private static boolean runsOk(String php) {
        try {
            Process p = new ProcessBuilder(php, "-v")
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            if (!p.waitFor(4, java.util.concurrent.TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static String host() {
        try {
            String h = URI.create(LeaderboardClient.baseUrl).getHost();
            return h != null ? h : "127.0.0.1";
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private static int port() {
        try {
            int p = URI.create(LeaderboardClient.baseUrl).getPort();
            return p > 0 ? p : 8000;
        } catch (Exception e) {
            return 8000;
        }
    }

    private static void log(String message) {
        System.out.println("[OVERCLOCK dev] " + message);
    }
}
