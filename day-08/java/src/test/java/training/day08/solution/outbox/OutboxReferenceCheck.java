package training.day08.solution.outbox;

import org.junit.jupiter.api.Test;
import training.day08.support.WorkflowClock;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class OutboxReferenceCheck {
    @Test void acceptsBusinessAndEventTogetherAndRejectsConflictingReplay() {
        var clock = new WorkflowClock();
        var outbox = new Outbox(clock, Duration.ofMinutes(1), Duration.ofSeconds(5));
        var first = outbox.accept("e1", "a", "paid");
        assertEquals("paid", outbox.businessState("a").orElseThrow());
        assertEquals(first, outbox.accept("e1", "a", "paid"));
        assertThrows(IllegalArgumentException.class, () -> outbox.accept("e1", "a", "cancelled"));
        assertEquals(1, outbox.ready(10).size());
        assertEquals("paid", outbox.businessState("a").orElseThrow());
        assertThrows(UnsupportedOperationException.class, () -> outbox.ready(1).clear());
    }

    @Test void sendThenCrashCanRepeatButReceiverProcessesOnce() {
        var outbox = new Outbox(new WorkflowClock(), Duration.ofMinutes(1), Duration.ofSeconds(5));
        var receiver = new Outbox.Receiver();
        outbox.accept("e", "a", "paid");
        assertTrue(receiver.process(outbox.ready(1).getFirst()));
        // Worker stops before recording the transport acknowledgement.
        assertFalse(receiver.process(outbox.ready(1).getFirst()));
        assertEquals(1, receiver.processedCount());
        assertEquals(Outbox.State.DELIVERED, outbox.acknowledgeDelivery("e").state());
        assertTrue(outbox.ready(1).isEmpty());
    }

    @Test void deliveryDoesNotImplyProcessingAndExpiryDoesNotUndoBusinessChange() {
        var clock = new WorkflowClock();
        var outbox = new Outbox(clock, Duration.ofSeconds(10), Duration.ofSeconds(3));
        var receiver = new Outbox.Receiver();
        outbox.accept("delivered", "a", "paid");
        outbox.acknowledgeDelivery("delivered");
        assertEquals(0, receiver.processedCount());
        outbox.accept("expires", "b", "paid");
        outbox.retryLater("expires");
        assertTrue(outbox.ready(1).isEmpty());
        clock.advance(Duration.ofSeconds(3));
        assertEquals(1, outbox.ready(1).size());
        clock.advance(Duration.ofSeconds(7));
        assertTrue(outbox.ready(1).isEmpty());
        assertEquals(Outbox.State.EXPIRED, outbox.acknowledgeDelivery("expires").state());
        assertEquals("paid", outbox.businessState("b").orElseThrow());
    }

    @Test void rejectsInvalidInputsAndUnknownIds() {
        var clock = new WorkflowClock();
        assertThrows(IllegalArgumentException.class, () -> new Outbox(clock, Duration.ZERO, Duration.ofSeconds(1)));
        var outbox = new Outbox(clock, Duration.ofSeconds(2), Duration.ofSeconds(1));
        assertThrows(NullPointerException.class, () -> outbox.accept(null, "a", "b"));
        assertThrows(IllegalArgumentException.class, () -> outbox.ready(0));
        assertThrows(IllegalArgumentException.class, () -> outbox.retryLater("unknown"));
    }
}
