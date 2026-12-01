package Utils;

import java.util.Locale;
import java.util.function.LongSupplier;

// Measures real elapsed time independently of the game's frame rate.
public class SpeedrunTimer {
    public static final long SECRET_LEVEL_BONUS_MILLIS = 30_000L;

    private final LongSupplier clock;
    private long elapsedNanos;
    private long segmentStartedAt;
    private long bonusMillis;
    private boolean started;
    private boolean running;
    private boolean finished;

    public SpeedrunTimer() {
        this(System::nanoTime);
    }

    public SpeedrunTimer(LongSupplier clock) {
        this.clock = clock;
    }

    public void reset() {
        elapsedNanos = 0;
        bonusMillis = 0;
        started = false;
        running = false;
        finished = false;
    }

    public void start() {
        if (!started) {
            started = true;
            resume();
        }
    }

    public void pause() {
        if (running) {
            elapsedNanos += clock.getAsLong() - segmentStartedAt;
            running = false;
        }
    }

    public void resume() {
        if (started && !running && !finished) {
            segmentStartedAt = clock.getAsLong();
            running = true;
        }
    }

    public void finish() {
        if (started) {
            pause();
            finished = true;
        }
    }

    public void applyBonusMillis(long bonusMillis) {
        if (bonusMillis > 0) {
            this.bonusMillis += bonusMillis;
        }
    }

    public void addSecretLevelBonus() {
        applyBonusMillis(SECRET_LEVEL_BONUS_MILLIS);
    }

    public long getRawElapsedMillis() {
        long totalNanos = elapsedNanos;
        if (running) {
            totalNanos += clock.getAsLong() - segmentStartedAt;
        }
        return totalNanos / 1_000_000L;
    }

    public long getBonusMillis() {
        return bonusMillis;
    }

    public long getElapsedMillis() {
        return Math.max(0L, getRawElapsedMillis() - bonusMillis);
    }

    public static String formatMillis(long millis) {
        long clamped = Math.max(0L, millis);
        return String.format(Locale.ROOT, "%02d:%02d.%03d",
                clamped / 60_000, (clamped / 1_000) % 60, clamped % 1_000);
    }

    public String getFormattedRawTime() {
        return formatMillis(getRawElapsedMillis());
    }

    public String getFormattedTime() {
        return formatMillis(getElapsedMillis());
    }

    public SpeedrunRank getRank() {
        return SpeedrunRank.fromElapsedMillis(getElapsedMillis());
    }
}
