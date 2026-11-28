package training.day08.solution.matching;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** One-city, process-local matching model. Coordinates are integer grid units. */
public final class DriverMatcher {
    public enum State { OPEN, ASSIGNED, EXPIRED, REJECTED }
    public record Driver(String id, int x, int y, Instant observedAt, boolean online) { }
    public record Offer(String id, String tripId, String driverId, Duration ttl, Instant expiresAt, State state) { }
    private final Clock clock;
    private final Duration locationMaxAge;
    private final Map<String, Driver> drivers = new LinkedHashMap<>();
    private final Map<String, Offer> offers = new LinkedHashMap<>();
    private final Map<String, String> tripAssignments = new LinkedHashMap<>();
    private final Map<String, String> driverAssignments = new LinkedHashMap<>();
    private final Set<String> pendingNotifications = new LinkedHashSet<>();

    public DriverMatcher(Clock clock, Duration locationMaxAge) {
        this.clock = Objects.requireNonNull(clock);
        this.locationMaxAge = positive(locationMaxAge);
    }

    public synchronized Driver updateDriver(String id, int x, int y, Instant observedAt, boolean online) {
        text(id); Objects.requireNonNull(observedAt);
        if (observedAt.isAfter(clock.instant())) throw new IllegalArgumentException("future observation");
        Driver incoming = new Driver(id, x, y, observedAt, online);
        Driver old = drivers.get(id);
        if (old != null && observedAt.isBefore(old.observedAt())) return old;
        if (old != null && observedAt.equals(old.observedAt()) && !old.equals(incoming)) {
            throw new IllegalArgumentException("conflicting observation");
        }
        drivers.put(id, incoming);
        return incoming;
    }

    public synchronized List<Driver> nearby(int x, int y, int maxDistance) {
        if (maxDistance < 0) throw new IllegalArgumentException("negative distance");
        Instant now = clock.instant();
        expire(now);
        return drivers.values().stream()
                .filter(d -> fresh(d, now) && !driverAssignments.containsKey(d.id()) && !openForDriver(d.id()))
                .filter(d -> distance(d, x, y) <= maxDistance)
                .sorted(Comparator.comparingLong((Driver d) -> distance(d, x, y)).thenComparing(Driver::id))
                .toList();
    }

    public synchronized Offer offer(String id, String tripId, String driverId, Duration ttl) {
        text(id); text(tripId); text(driverId); positive(ttl);
        Instant now = clock.instant();
        Offer old = offers.get(id);
        if (old != null) {
            if (!old.tripId().equals(tripId) || !old.driverId().equals(driverId) || !old.ttl().equals(ttl)) {
                throw new IllegalArgumentException("offer ID conflict");
            }
            expire(now);
            return offers.get(id);
        }
        Driver driver = drivers.get(driverId);
        if (driver == null) throw new IllegalArgumentException("unknown driver");
        Instant deadline = now.plus(ttl);
        expire(now);
        boolean available = fresh(driver, now) && !driverAssignments.containsKey(driverId)
                && !tripAssignments.containsKey(tripId) && !openForDriver(driverId)
                && offers.values().stream().noneMatch(o -> o.state() == State.OPEN && o.tripId().equals(tripId));
        Offer result = new Offer(id, tripId, driverId, ttl, deadline, available ? State.OPEN : State.REJECTED);
        offers.put(id, result);
        return result;
    }

    public synchronized Offer accept(String id) {
        required(id);
        Instant now = clock.instant();
        expire(now);
        Offer offer = offers.get(id);
        if (offer.state() != State.OPEN) return offer;
        State state = fresh(drivers.get(offer.driverId()), now) ? State.ASSIGNED : State.REJECTED;
        Offer result = withState(offer, state);
        if (state == State.ASSIGNED) {
            tripAssignments.put(offer.tripId(), offer.driverId());
            driverAssignments.put(offer.driverId(), offer.tripId());
            pendingNotifications.add(id);
        }
        offers.put(id, result);
        return result;
    }

    public synchronized Map<String, String> assignments() { return Map.copyOf(tripAssignments); }

    public synchronized List<Offer> pendingNotifications() {
        return pendingNotifications.stream().map(offers::get).toList();
    }

    public synchronized void acknowledgeNotification(String id) {
        if (required(id).state() != State.ASSIGNED) throw new IllegalStateException("offer was not assigned");
        pendingNotifications.remove(id);
    }

    private Offer required(String id) {
        text(id);
        Offer offer = offers.get(id);
        if (offer == null) throw new IllegalArgumentException("unknown offer");
        return offer;
    }

    private boolean openForDriver(String id) {
        return offers.values().stream().anyMatch(o -> o.state() == State.OPEN && o.driverId().equals(id));
    }

    private boolean fresh(Driver driver, Instant now) {
        return driver.online() && Duration.between(driver.observedAt(), now).compareTo(locationMaxAge) < 0;
    }

    private void expire(Instant now) {
        for (Offer offer : List.copyOf(offers.values())) {
            if (offer.state() == State.OPEN && !now.isBefore(offer.expiresAt())) {
                offers.put(offer.id(), withState(offer, State.EXPIRED));
            }
        }
    }

    private static Offer withState(Offer offer, State state) {
        return new Offer(offer.id(), offer.tripId(), offer.driverId(), offer.ttl(), offer.expiresAt(), state);
    }

    private static long distance(Driver driver, int x, int y) {
        return Math.abs((long) driver.x() - x) + Math.abs((long) driver.y() - y);
    }

    private static Duration positive(Duration value) {
        Objects.requireNonNull(value);
        if (value.isNegative() || value.isZero()) throw new IllegalArgumentException("duration must be positive");
        return value;
    }

    private static void text(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("blank value");
    }
}
