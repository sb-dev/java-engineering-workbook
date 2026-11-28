package training.day08.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

public final class WorkflowClock extends Clock {
    private volatile Instant time = Instant.parse("2026-01-01T00:00:00Z");
    public void advance(Duration duration) { time = time.plus(duration); }
    public void set(Instant instant) { time = Objects.requireNonNull(instant); }
    @Override public Instant instant() { return time; }
    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return Clock.fixed(time, zone); }
}
