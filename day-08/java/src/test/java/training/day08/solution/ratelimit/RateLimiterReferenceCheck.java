package training.day08.solution.ratelimit;

import org.junit.jupiter.api.Test;
import training.day08.support.WorkflowClock;
import training.day08.support.WorkflowRaces;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class RateLimiterReferenceCheck {
    @Test void keysAreIndependentAndExactBoundaryResetsQuota() {
        var clock = new WorkflowClock();
        var limiter = new FixedWindowRateLimiter(clock, 2, Duration.ofSeconds(10));
        assertEquals(1, limiter.allow("a").remaining());
        assertTrue(limiter.allow("a").allowed());
        assertFalse(limiter.allow("a").allowed());
        assertTrue(limiter.allow("b").allowed());
        clock.advance(Duration.ofSeconds(10));
        assertEquals(1, limiter.allow("a").remaining());
    }

    @Test void oneSharedWindowEnforcesLimitUnderContention() throws Exception {
        var limiter = new FixedWindowRateLimiter(new WorkflowClock(), 3, Duration.ofSeconds(10));
        var results = WorkflowRaces.run(20, i -> limiter.allow("shared"));
        assertEquals(3, results.stream().filter(FixedWindowRateLimiter.Decision::allowed).count());
    }

    @Test void rejectsInvalidArgumentsAndBackwardsTime() {
        var clock = new WorkflowClock();
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowRateLimiter(clock, 0, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowRateLimiter(clock, 1, Duration.ofNanos(1)));
        var limiter = new FixedWindowRateLimiter(clock, 1, Duration.ofSeconds(1));
        assertThrows(IllegalArgumentException.class, () -> limiter.allow(" "));
        assertThrows(NullPointerException.class, () -> limiter.allow(null));
        limiter.allow("a");
        clock.advance(Duration.ofSeconds(-1));
        assertThrows(IllegalStateException.class, () -> limiter.allow("a"));
    }
}
