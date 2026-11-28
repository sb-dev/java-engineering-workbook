package training.day08.solution.reservations;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import training.day08.solution.financial.MutableClock;
import static org.junit.jupiter.api.Assertions.*;

class ReservationBookReferenceCheck {
    @Test void confirmationOneNanosecondBeforeExpirySucceeds() {
        var clock = new MutableClock();
        var book = new ReservationBook(Set.of("seat"), clock, Duration.ofSeconds(1), tokens());
        var hold = book.hold("seat", "alice").orElseThrow();
        clock.advance(Duration.ofSeconds(1).minusNanos(1));
        assertTrue(book.confirm("seat", "alice", hold.token()).isPresent());
    }
    private static Supplier<String> tokens() {
        var sequence = new AtomicInteger();
        return () -> "hold-" + sequence.incrementAndGet();
    }
    @Test void sameOwnerRetryKeepsTokenAndDeadlineAndReplacementRejectsOldConfirmation() {
        var clock = new MutableClock();
        var book = new ReservationBook(Set.of("seat"), clock, Duration.ofSeconds(30), tokens());
        var first = book.hold("seat", "alice").orElseThrow();
        clock.advance(Duration.ofSeconds(10));
        assertEquals(first, book.hold("seat", "alice").orElseThrow());
        assertTrue(book.hold("seat", "bob").isEmpty());
        clock.advance(Duration.ofSeconds(20));
        assertTrue(book.confirm("seat", "alice", first.token()).isEmpty());
        var second = book.hold("seat", "bob").orElseThrow();
        assertTrue(book.confirm("seat", "alice", first.token()).isEmpty());
        assertTrue(book.confirm("seat", "alice", second.token()).isEmpty());
        var booking = book.confirm("seat", "bob", second.token()).orElseThrow();
        clock.advance(Duration.ofDays(1));
        assertEquals(booking, book.confirm("seat", "bob", second.token()).orElseThrow());
        assertEquals("booking-" + second.token(), booking.bookingId());
        assertEquals("bob", book.bookings().get("seat").customerId());
        assertTrue(book.hold("seat", "alice").isEmpty());
    }
    @Test void identityTokensAndInvalidInputsAreChecked() {
        var clock = new MutableClock();
        var book = new ReservationBook(Set.of("seat", "other"), clock, Duration.ofSeconds(1), tokens());
        var hold = book.hold("seat", "alice").orElseThrow();
        assertTrue(book.confirm("seat", "bob", hold.token()).isEmpty());
        assertTrue(book.confirm("other", "alice", hold.token()).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> book.hold("unknown", "alice"));
        assertThrows(IllegalArgumentException.class, () -> book.confirm("seat", "alice", ""));
        assertThrows(IllegalArgumentException.class, () -> new ReservationBook(Set.of("seat"), clock, Duration.ZERO, tokens()));
        assertThrows(UnsupportedOperationException.class, () -> book.bookings().clear());
        var broken = new ReservationBook(Set.of("seat"), clock, Duration.ofSeconds(1), () -> "same");
        broken.hold("seat", "alice");
        clock.advance(Duration.ofSeconds(1));
        assertThrows(IllegalStateException.class, () -> broken.hold("seat", "bob"));
        assertTrue(broken.bookings().isEmpty());
    }
    @Test void onlyOneConcurrentCustomerGetsTheLastSeat() throws Exception {
        var book = new ReservationBook(Set.of("seat"), new MutableClock(), Duration.ofMinutes(1), tokens());
        var go = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> { go.await(); return book.hold("seat", "a").isPresent(); });
            var b = executor.submit(() -> { go.await(); return book.hold("seat", "b").isPresent(); });
            go.countDown();
            assertNotEquals(a.get(5, TimeUnit.SECONDS), b.get(5, TimeUnit.SECONDS));
        }
    }
    @Test void appointmentTransferUsesTheSameRulesWithoutAnotherEngine() {
        var clock = new MutableClock();
        var book = new ReservationBook(Set.of("clinician-7@2026-02-03T09:00Z", "clinician-7@2026-02-03T09:30Z"),
                clock, Duration.ofMinutes(5), tokens());
        var a = book.hold("clinician-7@2026-02-03T09:00Z", "patient-a").orElseThrow();
        assertTrue(book.hold("clinician-7@2026-02-03T09:00Z", "patient-b").isEmpty());
        var b = book.hold("clinician-7@2026-02-03T09:30Z", "patient-b").orElseThrow();
        assertTrue(book.confirm(a.seatId(), "patient-a", a.token()).isPresent());
        assertTrue(book.confirm(b.seatId(), "patient-b", b.token()).isPresent());
        assertEquals(2, book.bookings().size());
    }
}
