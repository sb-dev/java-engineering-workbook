package training.day08.exercise.cash;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public final class CashAllocator {
    public enum Result { RESERVED, RELEASED, INSUFFICIENT_CASH, STALE_DATA }
    public record Snapshot(long postedBalance, long commitments, long customerAvailable,
                           long bankCash, long bankAvailable, long usableCash, boolean feedFresh) {}
    public CashAllocator(long postedBalance, long bankCash, Instant observedAt, Duration maxAge, Clock clock) { /* TODO */ }
    public Result reserve(String payoutId, long amountMinor) { throw new UnsupportedOperationException("TODO"); }
    public boolean release(String payoutId) { throw new UnsupportedOperationException("TODO"); }
    public void updateBankCash(long amountMinor, Instant at) { throw new UnsupportedOperationException("TODO"); }
    public Snapshot snapshot() { throw new UnsupportedOperationException("TODO"); }
}
