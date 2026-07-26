package com.overclock.game.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.overclock.game.OverclockGame;
import com.overclock.game.net.DevServer;

/** Desktop entry point. Configures the window and starts the game. */
public class Lwjgl3Launcher {

    public static void main(String[] args) {
        // Dev build: bring the Operator Network up so score tracking just works.
        // No-op if a server is already running, or if php/web are unavailable.
        DevServer.startIfNeeded();

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("OVERCLOCK");
        config.setWindowedMode(1280, 720);
        config.setResizable(true);

        // Frame pacing. vsync already paces us to the monitor, so the software
        // FPS cap has to sit ABOVE the refresh rate. When both limit to the same
        // rate they beat against each other and the render thread sleeps through
        // whole frames, which is what makes the mouse aim feel laggy and stick.
        // refreshRate + 1 leaves vsync in charge and keeps the cap as a guard.
        config.useVsync(true);
        config.setForegroundFPS(refreshRate() + 1);

        new Lwjgl3Application(new OverclockGame(), config);
    }

    /** Primary monitor refresh rate, with a sane fallback if it cannot be read. */
    private static int refreshRate() {
        try {
            int hz = Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate;
            return hz > 0 ? hz : 60;
        } catch (Exception e) {
            return 60;
        }
    }
}
