package training.day08.solution.reservations;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

public final class ReservationBook {
    public record Hold(String token, String seatId, String customerId, Instant expiresAt) {}
    public record Booking(String bookingId, String seatId, String customerId, String holdToken) {}
    private final Set<String> seats;
    private final Clock clock;
    private final Duration ttl;
    private final Supplier<String> tokens;
    private final Set<String> issued = new HashSet<>();
    private final Map<String, Hold> current = new HashMap<>();
    private final Map<String, Booking> booked = new HashMap<>();

    public ReservationBook(Set<String> seats, Clock clock, Duration ttl, Supplier<String> tokens) {
        if (seats == null || clock == null || ttl == null || ttl.isZero() || ttl.isNegative() || tokens == null)
            throw new IllegalArgumentException("seats, clock, positive TTL and token supplier required");
        seats.forEach(ReservationBook::text);
        this.seats = Set.copyOf(seats); this.clock = clock; this.ttl = ttl; this.tokens = tokens;
    }

    public synchronized Optional<Hold> hold(String seatId, String authenticatedCustomerId) {
        validateSeatAndCustomer(seatId, authenticatedCustomerId);
        Instant now = clock.instant();
        if (booked.containsKey(seatId)) return Optional.empty();
        Hold oldHold = current.get(seatId);
        if (oldHold != null && now.isBefore(oldHold.expiresAt()))
            return oldHold.customerId().equals(authenticatedCustomerId) ? Optional.of(oldHold) : Optional.empty();
        Instant expiresAt = now.plus(ttl);
        String token = tokens.get();
        if (token == null || token.isBlank() || issued.contains(token))
            throw new IllegalStateException("token supplier must return a fresh non-blank token");
        Hold hold = new Hold(token, seatId, authenticatedCustomerId, expiresAt);
        issued.add(token); current.put(seatId, hold);
        return Optional.of(hold);
    }

    public synchronized Optional<Booking> confirm(String seatId, String authenticatedCustomerId, String token) {
        validateSeatAndCustomer(seatId, authenticatedCustomerId);
        text(token);
        Instant now = clock.instant();
        Booking existing = booked.get(seatId);
        if (existing != null)
            return existing.customerId().equals(authenticatedCustomerId) && existing.holdToken().equals(token)
                    ? Optional.of(existing) : Optional.empty();
        Hold hold = current.get(seatId);
        if (hold == null || !hold.customerId().equals(authenticatedCustomerId) || !hold.token().equals(token)
                || !now.isBefore(hold.expiresAt())) return Optional.empty();
        Booking booking = new Booking("booking-" + token, seatId, authenticatedCustomerId, token);
        booked.put(seatId, booking); current.remove(seatId);
        return Optional.of(booking);
    }

    public synchronized Map<String, Booking> bookings() { return Map.copyOf(booked); }
    private void validateSeatAndCustomer(String seat, String customer) {
        text(seat); text(customer);
        if (!seats.contains(seat)) throw new IllegalArgumentException("unknown seat");
    }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("non-blank text required");
    }
}
