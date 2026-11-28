package training.day08.solution.cash;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public final class CashAllocator {
    public enum Result { RESERVED, RELEASED, INSUFFICIENT_CASH, STALE_DATA }
    public record Snapshot(long postedBalance, long commitments, long customerAvailable,
                           long bankCash, long bankAvailable, long usableCash, boolean feedFresh) {}
    private record Reservation(long amount, boolean released) {}
    private final long postedBalance;
    private final Clock clock;
    private final Duration maxAge;
    private final Map<String, Reservation> reservations = new HashMap<>();
    private long bankCash;
    private Instant observedAt;
    private long commitments;

    public CashAllocator(long postedBalance, long bankCash, Instant observedAt, Duration maxAge, Clock clock) {
        if (postedBalance < 0 || bankCash < 0 || observedAt == null || maxAge == null
                || maxAge.isNegative() || maxAge.isZero() || clock == null || observedAt.isAfter(clock.instant()))
            throw new IllegalArgumentException("invalid initial cash position");
        this.postedBalance = postedBalance; this.bankCash = bankCash; this.observedAt = observedAt;
        this.maxAge = maxAge; this.clock = clock;
    }

    public synchronized Result reserve(String payoutId, long amountMinor) {
        text(payoutId);
        if (amountMinor <= 0) throw new IllegalArgumentException("positive amount required");
        Reservation previous = reservations.get(payoutId);
        if (previous != null) {
            if (previous.amount() != amountMinor) throw new IllegalArgumentException("payout ID conflict");
            return previous.released() ? Result.RELEASED : Result.RESERVED;
        }
        Snapshot current = snapshot();
        if (!current.feedFresh()) return Result.STALE_DATA;
        if (amountMinor > current.usableCash()) return Result.INSUFFICIENT_CASH;
        commitments = Math.addExact(commitments, amountMinor);
        reservations.put(payoutId, new Reservation(amountMinor, false));
        return Result.RESERVED;
    }

    public synchronized boolean release(String payoutId) {
        text(payoutId);
        Reservation previous = reservations.get(payoutId);
        if (previous == null || previous.released()) return false;
        commitments -= previous.amount();
        reservations.put(payoutId, new Reservation(previous.amount(), true));
        return true;
    }

    public synchronized void updateBankCash(long amountMinor, Instant at) {
        if (amountMinor < 0 || at == null || at.isAfter(clock.instant()) || at.isBefore(observedAt))
            throw new IllegalArgumentException("invalid bank observation");
        if (at.equals(observedAt) && amountMinor != bankCash)
            throw new IllegalArgumentException("conflicting bank observation");
        bankCash = amountMinor; observedAt = at;
    }

    public synchronized Snapshot snapshot() {
        long customer = postedBalance - commitments;
        long bank = bankCash - commitments;
        Duration age = Duration.between(observedAt, clock.instant());
        boolean fresh = !age.isNegative() && age.compareTo(maxAge) <= 0;
        return new Snapshot(postedBalance, commitments, customer, bankCash, bank, Math.max(0, Math.min(customer, bank)), fresh);
    }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("payout ID required");
    }
}
