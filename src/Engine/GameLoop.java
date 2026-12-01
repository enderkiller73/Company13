package Engine;

public class GameLoop {
    private GamePanel gamePanel;

    public GameLoop(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    public Runnable getGameLoopProcess() {
        if (Config.GAME_LOOP_TYPE == GameLoopType.MAX_PERFORMANCE) {
            return getMaxPerformanceModeGameLoop();
        }
        else if (Config.GAME_LOOP_TYPE == GameLoopType.POWER_SAVER){
            return getPowerSaverGameLoop();
        }
        else {
            throw new IllegalStateException("Invalid Game Loop Type");
        }
    }

    // a slightly modified version of the Minecraft game loop
    // designed to SEND IT so that the game runs as best as it can
    private Runnable getMaxPerformanceModeGameLoop() {
        return new Runnable() {
            @Override
            public void run() {
                // FPS and UPS are tied together for engine simplicity
                final double targetFrameNanos = 1_000_000_000.0 / Config.TARGET_FPS;
                final int maxUpdatesBeforeRender = 5;

                long previousTime = System.nanoTime();
                double delta = 0;
                int frames = 0;
                long fpsWindowStartNanos = previousTime;

                while (!Thread.currentThread().isInterrupted()) {
                    long currentTime = System.nanoTime();
                    delta += (currentTime - previousTime) / targetFrameNanos;
                    previousTime = currentTime;
                    if (delta > maxUpdatesBeforeRender) {
                        delta = maxUpdatesBeforeRender;
                    }

                    boolean updated = false;
                    while (delta >= 1) {
                        gamePanel.update();
                        gamePanel.setDoPaint(true);
                        delta--;
                        updated = true;
                    }

                    if (updated) {
                        long now = System.nanoTime();
                        long fpsElapsed = now - fpsWindowStartNanos;
                        if (fpsElapsed >= 1_000_000_000L) {
                            gamePanel.setCurrentFPS(frames);
                            frames = 0;
                            fpsWindowStartNanos = (fpsElapsed >= 2_000_000_000L)
                                    ? now
                                    : fpsWindowStartNanos + 1_000_000_000L;
                        }
                        gamePanel.repaint();
                        frames++;
                    }
                }
            }
        };
    }

    // Fixed 60 FPS loop designed to yield CPU cleanly between frames
    private Runnable getPowerSaverGameLoop() {
        return new Runnable() {
            @Override
            public void run() {
                // UPS and FPS are tied together for engine simplicity
                final double targetFrameNanos = 1_000_000_000.0 / Config.TARGET_FPS;
                final int maxUpdatesBeforeRender = 5;

                long baseNanos = System.nanoTime();
                long frameIndex = 0;
                long fpsWindowStartNanos = baseNanos;
                int frames = 0;

                while (!Thread.currentThread().isInterrupted()) {
                    long now = System.nanoTime();
                    int updateCount = 0;

                    while (now >= baseNanos + Math.round(frameIndex * targetFrameNanos)
                            && updateCount < maxUpdatesBeforeRender) {
                        gamePanel.update();
                        gamePanel.setDoPaint(true);
                        frameIndex++;
                        updateCount++;
                    }

                    long nextFrameNanos = baseNanos + Math.round(frameIndex * targetFrameNanos);
                    // Prevent spiral of catch-up updates after long stalls
                    if (now - nextFrameNanos > targetFrameNanos * maxUpdatesBeforeRender) {
                        baseNanos = now;
                        frameIndex = 0;
                        nextFrameNanos = now;
                    }

                    if (updateCount > 0) {
                        long fpsElapsed = now - fpsWindowStartNanos;
                        if (fpsElapsed >= 1_000_000_000L) {
                            gamePanel.setCurrentFPS(frames);
                            frames = 0;
                            fpsWindowStartNanos = (fpsElapsed >= 2_000_000_000L)
                                    ? now
                                    : fpsWindowStartNanos + 1_000_000_000L;
                        }
                        gamePanel.repaint();
                        frames++;
                    }

                    long remainingNanos = nextFrameNanos - System.nanoTime();
                    while (remainingNanos > 0) {
                        if (remainingNanos > 2_000_000L) {
                            try {
                                Thread.sleep(1);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                return;
                            }
                        } else {
                            Thread.yield();
                        }
                        remainingNanos = nextFrameNanos - System.nanoTime();
                    }
                }
            }
        };
    }
}
