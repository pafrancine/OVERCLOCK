package com.overclock.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.overclock.game.OverclockGame;
import com.overclock.game.net.LeaderboardClient;

/**
 * Game over / victory screen. Shows the run summary, lets the pilot enter a
 * name, and submits the run to the Operator Network over HTTP. On success it
 * shows the returned global rank and fetches the top 10 for an in-game board.
 *
 * Submission is optional and never blocks the restart path: ESC leaves the name
 * field, after which R / T restart or return to the title, and a missing server
 * just shows a friendly message.
 */
public class GameOverScreen extends BaseScreen {

    private enum State { NAMING, SUBMITTING, SUBMITTED, FAILED, SKIPPED }

    /** True while the name field owns the keyboard, so R/T are letters, not nav. */
    private boolean isTyping() {
        return state == State.NAMING || state == State.FAILED;
    }

    private static final int NAME_MAX = 16;

    private State state = State.NAMING;
    private final StringBuilder name = new StringBuilder();
    private String message = "";
    private int rank = -1;

    // In-game leaderboard (fetched after a successful submit).
    private String[] topNames;
    private int[] topWaves;
    private float[] topTimes;

    private boolean cursorOn = true;
    private float cursorTimer = 0f;

    /**
     * Keyboard input is ignored until every key has been released once. The
     * player usually arrives here still holding WASD from the run, and those
     * held keys would otherwise spam letters straight into the name field.
     */
    private boolean armed = false;

    public GameOverScreen(OverclockGame game) {
        super(game);
        name.append(game.pilotName); // pre-fill with the remembered name
    }

    @Override
    public void show() {
        // Capture typed characters for the name field.
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char c) {
                if (!armed) return false;
                if (state != State.NAMING && state != State.FAILED) return false;
                if (c == '\b') { // backspace
                    if (name.length() > 0) name.deleteCharAt(name.length() - 1);
                    return true;
                }
                if (c == '\r' || c == '\n') {
                    submit();
                    return true;
                }
                if (name.length() < NAME_MAX && isAllowed(c)) {
                    name.append(c);
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /** Mirrors the server regex class: ^[A-Za-z0-9 _-]$ */
    private boolean isAllowed(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                || (c >= '0' && c <= '9') || c == ' ' || c == '_' || c == '-';
    }

    private void submit() {
        String pilot = name.toString().trim();
        if (pilot.isEmpty()) {
            message = "Enter a pilot name first.";
            return;
        }
        game.pilotName = pilot;
        state = State.SUBMITTING;
        message = "transmitting to the Operator Network...";

        LeaderboardClient.submitRun(pilot, game.lastRun, new LeaderboardClient.SubmitListener() {
            @Override
            public void onSuccess(int r) {
                rank = r;
                state = State.SUBMITTED;
                message = "";
                fetchBoard();
            }

            @Override
            public void onFailure(String msg) {
                state = State.FAILED;
                message = msg;
            }
        });
    }

    private void fetchBoard() {
        LeaderboardClient.fetchTop(new LeaderboardClient.TopListener() {
            @Override
            public void onSuccess(String[] names, int[] waves, float[] times) {
                topNames = names; topWaves = waves; topTimes = times;
            }
            @Override
            public void onFailure(String msg) { /* board is optional; ignore */ }
        });
    }

    private void handleNav() {
        if (!armed) return;

        // While the pilot is typing a name, R and T are letters. Polling them as
        // nav keys here would make any name containing "r" or "t" (Rust_Kid,
        // NOVA-7, most real names) restart the run mid-word. ESC leaves the
        // field, and after that the shortcuts behave normally.
        if (isTyping()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                state = State.SKIPPED;
                message = "";
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            game.setScreen(new GameScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            game.setScreen(new TitleScreen(game));
            dispose();
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.L)
                && (state == State.SUBMITTED || state == State.SKIPPED)) {
            Gdx.net.openURI(LeaderboardClient.baseUrl + "/index.php");
        }
    }

    private static String fmtTime(float seconds) {
        int s = (int) (seconds + 0.5f);
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    @Override
    public void render(float delta) {
        if (!armed && !Gdx.input.isKeyPressed(Input.Keys.ANY_KEY)) {
            armed = true;
        }
        handleNav();
        if (game.getScreen() != this) return;

        cursorTimer += delta;
        if (cursorTimer > 0.4f) { cursorOn = !cursorOn; cursorTimer = 0f; }

        OverclockGame.RunResult r = game.lastRun;
        beginFrame();
        game.batch.begin();

        drawCentered("DRONE OFFLINE", 640f, HOT);
        drawCentered("survived  " + fmtTime(r.timeSurvived) + "    wave " + r.wave
                + "    kills " + r.kills + "    " + r.difficulty, 590f, DIM);

        // Name / submission block. Click results are collected and acted on
        // after batch.end(), since a screen switch mid-batch is unsafe.
        boolean clickSubmit = false, clickBoard = false, clickSkip = false;
        boolean clickRestart = false, clickTitle = false;
        switch (state) {
            case NAMING:
            case FAILED:
                String shown = name.toString() + (cursorOn ? "_" : " ");
                drawCentered("pilot:  " + shown, 510f, NEON);
                drawCentered("type a name (A-Z 0-9 _ -)", 470f, DIM);
                clickSubmit = drawButton("[ENTER]  submit run", 430f, HOT);
                if (!message.isEmpty()) drawCentered(message, 395f, HOT);
                break;
            case SKIPPED:
                drawCentered("run not submitted", 510f, DIM);
                clickBoard = drawButton("[L]  open leaderboard in browser", 470f, DIM);
                break;
            case SUBMITTING:
                drawCentered(message, 500f, DIM);
                break;
            case SUBMITTED:
                drawCentered("submitted as " + game.pilotName, 510f, NEON);
                drawCentered("global rank  #" + rank, 470f, HOT);
                clickBoard = drawButton("[L]  open full leaderboard in browser", 435f, DIM);
                drawTopBoard();
                break;
        }

        if (isTyping()) {
            clickSkip = drawButton("[ESC]  skip submitting", 120f, DIM);
        } else {
            clickRestart = drawButton("[R]  run again", 155f, DIM);
            clickTitle = drawButton("[T]  title", 110f, DIM);
        }
        game.batch.end();

        if (clickSubmit) {
            submit();
        } else if (clickSkip) {
            state = State.SKIPPED;
            message = "";
        } else if (clickBoard) {
            Gdx.net.openURI(LeaderboardClient.baseUrl + "/index.php");
        } else if (clickRestart) {
            game.setScreen(new GameScreen(game));
            dispose();
        } else if (clickTitle) {
            game.setScreen(new TitleScreen(game));
            dispose();
        }
    }

    private void drawTopBoard() {
        if (topNames == null || topNames.length == 0) return;
        drawCentered("- TOP PILOTS -", 380f, NEON);
        float y = 345f;
        int count = Math.min(5, topNames.length);
        for (int i = 0; i < count; i++) {
            String line = String.format("%d.  %-16s  %s   w%d", i + 1, topNames[i], fmtTime(topTimes[i]), topWaves[i]);
            drawCentered(line, y, i == 0 ? HOT : DIM);
            y -= 34f;
        }
    }

    @Override
    public void dispose() {
        Gdx.input.setInputProcessor(null);
    }
}
