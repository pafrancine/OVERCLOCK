package com.overclock.game.net;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.overclock.game.OverclockGame;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * The integration seam (CGM 328 <-> CIS 333). Talks to the Operator Network
 * over plain HTTP using LibGDX's own networking ({@code Gdx.net}).
 *
 *   submitRun(...)  POSTs a finished run to submit.php and returns the rank.
 *   fetchTop(...)   GETs index.php?format=json for an in-game top-10 board.
 *
 * The two apps stay independent: this only knows the HTTP contract, and the
 * web app is fully testable on its own. If the server is not running, the
 * callbacks report a friendly failure instead of crashing the game.
 *
 * All callbacks are marshalled back onto the render thread via
 * {@code Gdx.app.postRunnable}, so screen code can touch UI state safely.
 */
public final class LeaderboardClient {

    /**
     * Where the Operator Network lives. Uses the literal IPv4 loopback
     * (not "localhost") on purpose: PHP's built-in server often binds only
     * IPv6 (::1) on Windows when started as `localhost`, while the Java HTTP
     * client resolves "localhost" to IPv4 (127.0.0.1) first, which then gets
     * "connection refused". Pinning both sides to 127.0.0.1 avoids the mismatch.
     * Run the web app to match with: `php -S 127.0.0.1:8000`.
     */
    public static String baseUrl = "http://127.0.0.1:8000";

    private LeaderboardClient() {}

    public interface SubmitListener {
        void onSuccess(int rank);
        void onFailure(String message);
    }

    public interface TopListener {
        /** names[i] / times[i] are parallel arrays, best first. */
        void onSuccess(String[] names, int[] waves, float[] times);
        void onFailure(String message);
    }

    /** POST a run to submit.php. Fields: name, score (seconds), wave, difficulty. */
    public static void submitRun(String name, OverclockGame.RunResult run, final SubmitListener listener) {
        String body = "name=" + enc(name)
                + "&score=" + run.timeSurvived
                + "&wave=" + run.wave
                + "&difficulty=" + enc(run.difficulty);

        HttpRequest req = new HttpRequestBuilder()
                .newRequest()
                .method(HttpMethods.POST)
                .url(baseUrl + "/submit.php?format=json")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .content(body)
                .build();

        Gdx.net.sendHttpRequest(req, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse httpResponse) {
                final int status = httpResponse.getStatus().getStatusCode();
                final String text = httpResponse.getResultAsString();
                Gdx.app.postRunnable(() -> {
                    try {
                        JsonValue json = new JsonReader().parse(text);
                        if (status == 200 && json != null && "ok".equals(json.getString("status", ""))) {
                            listener.onSuccess(json.getInt("rank", -1));
                        } else {
                            listener.onFailure(firstError(json, "Server rejected the run (HTTP " + status + ")."));
                        }
                    } catch (Exception e) {
                        listener.onFailure("Bad response from server.");
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() ->
                        listener.onFailure("Could not reach the Operator Network. Is `php -S 127.0.0.1:8000` running?"));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> listener.onFailure("Submission cancelled."));
            }
        });
    }

    /** GET the top 10 from index.php?format=json. */
    public static void fetchTop(final TopListener listener) {
        HttpRequest req = new HttpRequestBuilder()
                .newRequest()
                .method(HttpMethods.GET)
                .url(baseUrl + "/index.php?format=json")
                .header("Accept", "application/json")
                .build();

        Gdx.net.sendHttpRequest(req, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse httpResponse) {
                final String text = httpResponse.getResultAsString();
                Gdx.app.postRunnable(() -> {
                    try {
                        JsonValue json = new JsonReader().parse(text);
                        JsonValue top = json != null ? json.get("top") : null;
                        int n = top != null ? top.size : 0;
                        String[] names = new String[n];
                        int[] waves = new int[n];
                        float[] times = new float[n];
                        int i = 0;
                        for (JsonValue row = top != null ? top.child : null; row != null; row = row.next, i++) {
                            names[i] = row.getString("name", "?");
                            waves[i] = row.getInt("wave", 0);
                            times[i] = row.getFloat("score", 0f);
                        }
                        listener.onSuccess(names, waves, times);
                    } catch (Exception e) {
                        listener.onFailure("Bad response from server.");
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> listener.onFailure("Could not reach the Operator Network."));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> listener.onFailure("Fetch cancelled."));
            }
        });
    }

    /** Pull the first field error out of a JSON error body, if any. */
    private static String firstError(JsonValue json, String fallback) {
        if (json != null) {
            JsonValue errors = json.get("errors");
            if (errors != null && errors.child != null) {
                return errors.child.asString();
            }
        }
        return fallback;
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }
}
