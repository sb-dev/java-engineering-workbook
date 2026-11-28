package training.day08.solution.cash;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import training.day08.solution.financial.MutableClock;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.cash.CashAllocator.*;

class CashAllocatorReferenceCheck {
    @Test void separatesPostedCustomerAndBankCash() {
        var clock = new MutableClock();
        var allocator = new CashAllocator(100, 70, clock.instant(), Duration.ofSeconds(30), clock);
        assertEquals(Result.RESERVED, allocator.reserve("p", 40));
        assertEquals(new Snapshot(100, 40, 60, 70, 30, 30, true), allocator.snapshot());
        assertEquals(Result.INSUFFICIENT_CASH, allocator.reserve("too-large", 31));
        assertEquals(Result.RESERVED, allocator.reserve("p", 40));
        assertThrows(IllegalArgumentException.class, () -> allocator.reserve("p", 41));
        assertTrue(allocator.release("p"));
        assertFalse(allocator.release("p"));
        assertEquals(Result.RELEASED, allocator.reserve("p", 40));
        assertEquals(0, allocator.snapshot().commitments());
    }
    @Test void freshnessBoundaryAndUpdatedCashAreExplicit() {
        var clock = new MutableClock();
        var allocator = new CashAllocator(100, 100, clock.instant(), Duration.ofSeconds(30), clock);
        clock.advance(Duration.ofSeconds(30));
        assertEquals(Result.RESERVED, allocator.reserve("a", 40));
        clock.advance(Duration.ofNanos(1));
        assertEquals(Result.STALE_DATA, allocator.reserve("b", 10));
        allocator.updateBankCash(20, clock.instant());
        assertEquals(-20, allocator.snapshot().bankAvailable());
        assertEquals(0, allocator.snapshot().usableCash());
        assertEquals(Result.INSUFFICIENT_CASH, allocator.reserve("b", 10));
        assertThrows(IllegalArgumentException.class, () -> allocator.updateBankCash(21, clock.instant()));
        assertThrows(IllegalArgumentException.class, () -> allocator.updateBankCash(20, clock.instant().minusNanos(1)));
        assertThrows(IllegalArgumentException.class, () -> allocator.updateBankCash(21, clock.instant().plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> allocator.reserve("x", 0));
    }
    @Test void concurrentCommitmentsCannotOverallocate() throws Exception {
        var clock = new MutableClock();
        var allocator = new CashAllocator(100, 100, clock.instant(), Duration.ofSeconds(30), clock);
        var go = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> { go.await(); return allocator.reserve("a", 80); });
            var b = executor.submit(() -> { go.await(); return allocator.reserve("b", 80); });
            go.countDown();
            int reserved = (a.get(5, TimeUnit.SECONDS) == Result.RESERVED ? 1 : 0)
                    + (b.get(5, TimeUnit.SECONDS) == Result.RESERVED ? 1 : 0);
            assertEquals(1, reserved);
            assertEquals(80, allocator.snapshot().commitments());
        }
    }
}
