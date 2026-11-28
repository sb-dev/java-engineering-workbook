package training.day08.exercise.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public final class FixedWindowRateLimiter {
    public record Decision(boolean allowed, int remaining, Instant resetsAt) { }
    public FixedWindowRateLimiter(Clock clock, int limit, Duration window) {
        throw new UnsupportedOperationException("TODO B13");
    }
    public Decision allow(String key) {
        throw new UnsupportedOperationException("TODO B13");
    }
}
