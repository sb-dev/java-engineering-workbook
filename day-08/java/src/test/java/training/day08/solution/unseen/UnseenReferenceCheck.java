package training.day08.solution.unseen;

import org.junit.jupiter.api.Test;
import training.day08.support.WorkflowRaces;
import static org.junit.jupiter.api.Assertions.*;

class UnseenReferenceCheck {
    @Test void retainsAcceptedRejectedAndReleasedOutcomes() {
        var pool = new CapacityPool(2);
        var first = pool.acquire("1", "a", 2);
        assertEquals(first, pool.acquire("1", "a", 2));
        assertEquals(CapacityPool.State.REJECTED, pool.acquire("2", "b", 1).state());
        assertEquals(CapacityPool.State.RELEASED, pool.release("1").state());
        assertEquals(pool.release("1"), pool.acquire("1", "a", 2));
        assertEquals(2, pool.available());
        assertEquals(CapacityPool.State.REJECTED, pool.acquire("2", "b", 1).state());
    }

    @Test void simultaneousAllocationDoesNotExceedCapacity() throws Exception {
        var pool = new CapacityPool(1);
        var results = WorkflowRaces.run(16, i -> pool.acquire("r" + i, "owner", 1));
        assertEquals(1, results.stream().filter(r -> r.state() == CapacityPool.State.ACCEPTED).count());
        assertEquals(0, pool.available());
    }

    @Test void invalidAndConflictingRequestsDoNotChangeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new CapacityPool(0));
        var pool = new CapacityPool(3);
        pool.acquire("id", "owner", 1);
        assertThrows(IllegalArgumentException.class, () -> pool.acquire("id", "other", 1));
        assertThrows(IllegalArgumentException.class, () -> pool.acquire("id", "owner", 2));
        assertThrows(IllegalArgumentException.class, () -> pool.acquire("x", "owner", 0));
        assertThrows(IllegalArgumentException.class, () -> pool.release("unknown"));
        assertEquals(2, pool.available());
    }
}
