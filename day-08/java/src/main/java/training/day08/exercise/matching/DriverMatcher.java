package training.day08.exercise.matching;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class DriverMatcher {
    public enum State { OPEN, ASSIGNED, EXPIRED, REJECTED }
    public record Driver(String id, int x, int y, Instant observedAt, boolean online) { }
    public record Offer(String id, String tripId, String driverId, Duration ttl, Instant expiresAt, State state) { }
    public DriverMatcher(Clock clock, Duration locationMaxAge) {
        throw new UnsupportedOperationException("TODO B10");
    }
    public Driver updateDriver(String id, int x, int y, Instant observedAt, boolean online) {
        throw new UnsupportedOperationException("TODO B10");
    }
    public List<Driver> nearby(int x, int y, int maxDistance) {
        throw new UnsupportedOperationException("TODO B10");
    }
    public Offer offer(String id, String tripId, String driverId, Duration ttl) {
        throw new UnsupportedOperationException("TODO B10");
    }
    public Offer accept(String id) {
        throw new UnsupportedOperationException("TODO B10");
    }
    public Map<String, String> assignments() {
        throw new UnsupportedOperationException("TODO B10");
    }
    public List<Offer> pendingNotifications() {
        throw new UnsupportedOperationException("TODO B10");
    }
    public void acknowledgeNotification(String id) {
        throw new UnsupportedOperationException("TODO B10");
    }
}
