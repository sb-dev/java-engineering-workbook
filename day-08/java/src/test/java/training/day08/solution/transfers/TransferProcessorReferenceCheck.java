package training.day08.solution.transfers;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.transfers.TransferProcessor.*;

class TransferProcessorReferenceCheck {
    @Test void concurrentSameKeyPostsOnce() throws Exception {
        var processor = new TransferProcessor(Map.of("a", 100L, "b", 0L));
        var request = new TransferRequest("key", "a", "b", 80);
        var go = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> { go.await(); return processor.submit(request); });
            var second = executor.submit(() -> { go.await(); return processor.submit(request); });
            go.countDown();
            assertEquals(first.get(5, TimeUnit.SECONDS), second.get(5, TimeUnit.SECONDS));
            assertEquals(Map.of("a", 20L, "b", 80L), processor.balances());
            assertEquals(2, processor.ledger().size());
        }
    }
    @Test void postsBalancedEntriesAndReplaysOriginalResponse() {
        var input = new HashMap<>(Map.of("a", 100L, "b", 0L));
        var processor = new TransferProcessor(input);
        input.put("a", 0L);
        var request = new TransferRequest("k", "a", "b", 60);
        var result = processor.submit(request);
        assertEquals(new TransferResult("k", Status.POSTED, 40, 60), result);
        processor.submit(new TransferRequest("back", "b", "a", 10));
        assertEquals(result, processor.submit(request));
        assertEquals(Map.of("a", 50L, "b", 50L), processor.balances());
        assertEquals(0L, processor.ledger().stream().mapToLong(LedgerEntry::deltaMinor).sum());
        assertEquals(4, processor.ledger().size());
        assertThrows(UnsupportedOperationException.class, () -> processor.balances().put("a", 9L));
        assertThrows(UnsupportedOperationException.class, () -> processor.ledger().clear());
    }
    @Test void aDeclineIsReplayableAfterBalancesChange() {
        var processor = new TransferProcessor(Map.of("a", 0L, "b", 100L));
        var request = new TransferRequest("declined", "a", "b", 10);
        var declined = processor.submit(request);
        processor.submit(new TransferRequest("fund", "b", "a", 50));
        assertEquals(Status.DECLINED, declined.status());
        assertEquals(declined, processor.submit(request));
        assertEquals(Map.of("a", 50L, "b", 50L), processor.balances());
    }
    @Test void rejectsConflictInvalidInputsAndOverflowWithoutMutation() {
        var processor = new TransferProcessor(Map.of("a", 10L, "b", Long.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> processor.submit(new TransferRequest("x", "a", "b", 1)));
        assertEquals(Map.of("a", 10L, "b", Long.MAX_VALUE), processor.balances());
        assertTrue(processor.ledger().isEmpty());
        processor.submit(new TransferRequest("x", "b", "a", 1)); // overflow did not consume the key
        assertThrows(IllegalArgumentException.class, () -> processor.submit(new TransferRequest("x", "b", "a", 2)));
        assertThrows(IllegalArgumentException.class, () -> processor.submit(null));
        assertThrows(IllegalArgumentException.class, () -> processor.submit(new TransferRequest("n", "a", "a", 1)));
        assertThrows(IllegalArgumentException.class, () -> processor.submit(new TransferRequest("n", "a", "missing", 1)));
        assertThrows(IllegalArgumentException.class, () -> processor.submit(new TransferRequest("n", "a", "b", 0)));
        assertThrows(IllegalArgumentException.class, () -> new TransferProcessor(Map.of("a", -1L)));
    }
    @Test void concurrentSpendingCannotOverdraw() throws Exception {
        var processor = new TransferProcessor(Map.of("a", 100L, "b", 0L, "c", 0L));
        var go = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> { go.await(); return processor.submit(new TransferRequest("one", "a", "b", 80)); });
            var second = executor.submit(() -> { go.await(); return processor.submit(new TransferRequest("two", "a", "c", 80)); });
            go.countDown();
            int posted = (first.get(5, TimeUnit.SECONDS).status() == Status.POSTED ? 1 : 0)
                    + (second.get(5, TimeUnit.SECONDS).status() == Status.POSTED ? 1 : 0);
            assertEquals(1, posted);
            assertEquals(20L, processor.balances().get("a").longValue());
            assertEquals(2, processor.ledger().size());
        }
    }
}
