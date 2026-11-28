package training.day08.solution.subscriptions;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import static training.day08.solution.subscriptions.SubscriptionReducer.*;

class SubscriptionReducerReferenceCheck {
    @Test void copiesInitialSubscriptions() {
        var initial = new HashMap<>(Map.of("s", new State(0, Status.ACTIVE)));
        var reducer = new SubscriptionReducer(initial);
        initial.clear();
        assertEquals(Outcome.APPLIED, reducer.apply(new Event("e", "s", 1, Status.CANCELLED)));
        assertThrows(IllegalArgumentException.class, () -> new SubscriptionReducer(Map.of("s", new State(-1, Status.ACTIVE))));
    }
    @Test void preservesTheWorkbookBaselineAndRejectsCreation() {
        var reducer = new SubscriptionReducer(Map.of("S1", new State(40, Status.ACTIVE)));
        var e42 = new Event("E42", "S1", 42, Status.CANCELLED);
        assertEquals(Outcome.APPLIED, reducer.apply(e42));
        assertEquals(Outcome.STALE, reducer.apply(new Event("E41", "S1", 41, Status.ACTIVE)));
        assertEquals(Outcome.DUPLICATE, reducer.apply(e42));
        assertEquals(new State(42, Status.CANCELLED), reducer.state("S1").orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(new Event("new", "S2", 1, Status.ACTIVE)));
    }
    @Test void versionsNotArrivalTimeControlState() {
        var reducer = new SubscriptionReducer(Map.of("s", new State(0, Status.ACTIVE)));
        var newest = new Event("e2", "s", 2, Status.CANCELLED);
        assertEquals(Outcome.APPLIED, reducer.apply(newest));
        assertEquals(Outcome.STALE, reducer.apply(new Event("e1", "s", 1, Status.ACTIVE)));
        assertEquals(Outcome.DUPLICATE, reducer.apply(newest));
        assertEquals(new State(2, Status.CANCELLED), reducer.state("s").orElseThrow());
        assertTrue(reducer.state("unknown").isEmpty());
    }
    @Test void rejectsConflictingIdsAndCurrentVersionsWithoutChangingState() {
        var reducer = new SubscriptionReducer(Map.of("s", new State(0, Status.ACTIVE)));
        reducer.apply(new Event("e", "s", 4, Status.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(new Event("e", "s", 5, Status.ACTIVE)));
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(new Event("other", "s", 4, Status.CANCELLED)));
        assertEquals(Outcome.STALE, reducer.apply(new Event("same-state", "s", 4, Status.ACTIVE)));
        assertEquals(Outcome.APPLIED, reducer.apply(new Event("other", "s", 5, Status.CANCELLED)));
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(new Event("", "s", 1, Status.ACTIVE)));
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(new Event("n", "s", 0, Status.ACTIVE)));
        assertThrows(IllegalArgumentException.class, () -> reducer.apply(null));
    }
}
