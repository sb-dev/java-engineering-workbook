package training.day08.exercise.reservations;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

public final class ReservationBook {
    public record Hold(String token, String seatId, String customerId, Instant expiresAt) {}
    public record Booking(String bookingId, String seatId, String customerId, String holdToken) {}
    public ReservationBook(Set<String> seats, Clock clock, Duration ttl, Supplier<String> tokens) {
        // TODO: validate and initialise state.
    }
    public Optional<Hold> hold(String seatId, String authenticatedCustomerId) { throw new UnsupportedOperationException("TODO"); }
    public Optional<Booking> confirm(String seatId, String authenticatedCustomerId, String token) { throw new UnsupportedOperationException("TODO"); }
    public Map<String, Booking> bookings() { throw new UnsupportedOperationException("TODO"); }
}
