package training.day08.solution.matching;

import org.junit.jupiter.api.Test;
import training.day08.support.WorkflowClock;
import training.day08.support.WorkflowRaces;
import java.time.Duration;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DriverMatcherReferenceCheck {
    @Test void nearbyUsesFreshLocationsAndDeterministicDistanceOrder() {
        var clock = new WorkflowClock();
        var matcher = new DriverMatcher(clock, Duration.ofSeconds(10));
        matcher.updateDriver("b", 1, 0, clock.instant(), true);
        matcher.updateDriver("a", 0, 1, clock.instant(), true);
        matcher.updateDriver("c", 0, 0, clock.instant(), false);
        assertEquals(List.of("a", "b"), matcher.nearby(0, 0, 1).stream().map(DriverMatcher.Driver::id).toList());
        clock.advance(Duration.ofSeconds(10));
        assertTrue(matcher.nearby(0, 0, 1).isEmpty());
    }

    @Test void expirationAndGoingOfflinePreventAssignment() {
        var clock = new WorkflowClock();
        var matcher = new DriverMatcher(clock, Duration.ofMinutes(1));
        matcher.updateDriver("d", 0, 0, clock.instant(), true);
        matcher.offer("o1", "t1", "d", Duration.ofSeconds(2));
        clock.advance(Duration.ofSeconds(2));
        assertEquals(DriverMatcher.State.EXPIRED, matcher.accept("o1").state());
        matcher.offer("o2", "t1", "d", Duration.ofSeconds(2));
        matcher.updateDriver("d", 0, 0, clock.instant(), false);
        assertEquals(DriverMatcher.State.REJECTED, matcher.accept("o2").state());
        assertTrue(matcher.assignments().isEmpty());
    }

    @Test void assignmentRetryKeepsExactlyOnePendingNotification() {
        var clock = new WorkflowClock();
        var matcher = new DriverMatcher(clock, Duration.ofMinutes(1));
        matcher.updateDriver("d", 0, 0, clock.instant(), true);
        matcher.offer("o", "t", "d", Duration.ofSeconds(10));
        var assigned = matcher.accept("o");
        assertEquals(assigned, matcher.accept("o"));
        assertEquals("d", matcher.assignments().get("t"));
        assertEquals(1, matcher.pendingNotifications().size());
        matcher.acknowledgeNotification("o"); matcher.acknowledgeNotification("o");
        assertTrue(matcher.pendingNotifications().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> matcher.assignments().clear());
    }

    @Test void concurrentOffersCannotReserveOneDriverTwice() throws Exception {
        var clock = new WorkflowClock();
        var matcher = new DriverMatcher(clock, Duration.ofMinutes(1));
        matcher.updateDriver("d", 0, 0, clock.instant(), true);
        var offers = WorkflowRaces.run(12, i -> matcher.offer("o" + i, "t" + i, "d", Duration.ofSeconds(10)));
        assertEquals(1, offers.stream().filter(o -> o.state() == DriverMatcher.State.OPEN).count());
    }

    @Test void rejectsInvalidAndConflictingRequests() {
        var clock = new WorkflowClock();
        var matcher = new DriverMatcher(clock, Duration.ofSeconds(10));
        matcher.updateDriver("d", 0, 0, clock.instant(), true);
        assertThrows(IllegalArgumentException.class, () -> matcher.updateDriver("d", 1, 0, clock.instant(), true));
        assertThrows(IllegalArgumentException.class, () -> matcher.updateDriver("x", 0, 0, clock.instant().plusSeconds(1), true));
        assertThrows(IllegalArgumentException.class, () -> matcher.offer("o", "t", "missing", Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> matcher.nearby(0, 0, -1));
    }
}
