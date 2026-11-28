package training.day08.solution.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Limits are local to this object, not shared across application instances. */
public final class FixedWindowRateLimiter {
    public record Decision(boolean allowed, int remaining, Instant resetsAt) { }
    private record Window(long index, int used) { }
    private final Clock clock;
    private final int limit;
    private final long windowMillis;
    private final Map<String, Window> windows = new HashMap<>();
    private Instant lastTime;

    public FixedWindowRateLimiter(Clock clock, int limit, Duration window) {
        this.clock = Objects.requireNonNull(clock);
        Objects.requireNonNull(window);
        if (limit <= 0 || window.isNegative() || window.isZero() || window.getNano() % 1_000_000 != 0) {
            throw new IllegalArgumentException("positive limit and whole-millisecond window required");
        }
        this.windowMillis = window.toMillis();
        this.limit = limit;
    }

    public synchronized Decision allow(String key) {
        Objects.requireNonNull(key);
        if (key.isBlank()) throw new IllegalArgumentException("blank key");
        Instant now = clock.instant();
        if (lastTime != null && now.isBefore(lastTime)) throw new IllegalStateException("clock moved backwards");
        long index = Math.floorDiv(now.toEpochMilli(), windowMillis);
        Instant resetsAt = Instant.ofEpochMilli(Math.multiplyExact(Math.incrementExact(index), windowMillis));
        Window old = windows.get(key);
        int used = old != null && old.index() == index ? old.used() : 0;
        boolean allowed = used < limit;
        if (allowed) used++;
        windows.put(key, new Window(index, used));
        lastTime = now;
        return new Decision(allowed, limit - used, resetsAt);
    }
}
