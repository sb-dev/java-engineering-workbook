package training.day08.solution.reconciliation;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.reconciliation.Reconciler.*;

class ReconcilerReferenceCheck {
    @Test void restartRetainsEffectsAndSkipsRepeatedRows() {
        var rows = List.of(new BankRecord("b1", "t1", 90), new BankRecord("b1", "t1", 90),
                new BankRecord("b2", "t2", 200), new BankRecord("b3", "unknown", 7));
        var expected = Map.of("t1", 100L, "t2", 200L, "t3", 50L);
        var reconciler = new Reconciler(expected, rows);
        assertEquals(1, reconciler.processNext(1));
        var restored = Reconciler.restore(reconciler.checkpoint());
        assertEquals(4, restored.processNext(99));
        assertEquals(4, restored.processNext(99));
        assertEquals(List.of(new Correction("b1", "t1", -10)), restored.checkpoint().corrections());
        assertEquals(List.of(rows.get(3)), restored.checkpoint().unmatched());
        assertEquals(Set.of("t3"), restored.missingTransfers());
        var uninterrupted = new Reconciler(expected, rows);
        uninterrupted.processNext(Integer.MAX_VALUE);
        assertEquals(uninterrupted.checkpoint(), restored.checkpoint());
        assertThrows(UnsupportedOperationException.class, () -> restored.checkpoint().corrections().clear());
    }
    @Test void validatesAmbiguityAndKeepsInputsIndependent() {
        var expected = new HashMap<>(Map.of("t", 100L));
        var rows = new ArrayList<>(List.of(new BankRecord("b", "t", 90)));
        var reconciler = new Reconciler(expected, rows);
        expected.clear(); rows.clear();
        reconciler.processNext(1);
        assertEquals(100L, reconciler.checkpoint().expected().get("t").longValue());
        assertThrows(IllegalArgumentException.class, () -> reconciler.processNext(0));
        assertThrows(IllegalArgumentException.class, () -> new Reconciler(Map.of("t", 1L),
                List.of(new BankRecord("b", "t", 1), new BankRecord("b", "t", 2))));
        assertThrows(IllegalArgumentException.class, () -> new Reconciler(Map.of("t", 1L),
                List.of(new BankRecord("b", "t", 1), new BankRecord("c", "t", 1))));
        var saved = reconciler.checkpoint();
        var corrupt = new Snapshot(saved.expected(), saved.rows(), 1, List.of(), List.of());
        assertThrows(IllegalArgumentException.class, () -> Reconciler.restore(corrupt));
    }
}
