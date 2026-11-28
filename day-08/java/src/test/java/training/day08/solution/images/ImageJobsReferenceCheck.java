package training.day08.solution.images;

import org.junit.jupiter.api.Test;
import training.day08.support.WorkflowClock;
import training.day08.support.WorkflowRaces;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class ImageJobsReferenceCheck {
    @Test void duplicateUploadAndCompletionHaveOneNotification() {
        var jobs = new ImageJobs(new WorkflowClock(), Duration.ofSeconds(10), 2);
        var submitted = jobs.submit("j", "input/a");
        assertEquals(submitted, jobs.submit("j", "input/a"));
        var claim = jobs.claim("j").orElseThrow();
        var complete = jobs.complete("j", claim.attempts(), "output/a");
        assertEquals(complete, jobs.complete("j", claim.attempts(), "output/a"));
        assertEquals(1, jobs.pendingNotifications().size());
        jobs.acknowledgeNotification("j");
        jobs.complete("j", claim.attempts(), "output/a");
        assertTrue(jobs.pendingNotifications().isEmpty());
    }

    @Test void crashedWorkerCanBeReclaimedAndOldWorkerCannotCommit() {
        var clock = new WorkflowClock();
        var jobs = new ImageJobs(clock, Duration.ofSeconds(10), 2);
        jobs.submit("j", "input/a");
        var first = jobs.claim("j").orElseThrow();
        assertTrue(jobs.claim("j").isEmpty());
        clock.advance(Duration.ofSeconds(10));
        var second = jobs.claim("j").orElseThrow();
        assertEquals(2, second.attempts());
        assertThrows(IllegalStateException.class, () -> jobs.complete("j", first.attempts(), "stale"));
        assertEquals(ImageJobs.State.SUCCEEDED, jobs.complete("j", second.attempts(), "new").state());
    }

    @Test void exhaustedRetriesStopAndNotificationNeedsSuccess() {
        var jobs = new ImageJobs(new WorkflowClock(), Duration.ofSeconds(10), 2);
        jobs.submit("j", "input");
        assertThrows(IllegalStateException.class, () -> jobs.acknowledgeNotification("j"));
        jobs.claim("j");
        assertEquals(ImageJobs.State.QUEUED, jobs.fail("j", 1).state());
        jobs.claim("j");
        assertEquals(ImageJobs.State.FAILED, jobs.fail("j", 2).state());
        assertTrue(jobs.claim("j").isEmpty());
        assertTrue(jobs.pendingNotifications().isEmpty());
    }

    @Test void concurrentClaimsReturnOneLease() throws Exception {
        var jobs = new ImageJobs(new WorkflowClock(), Duration.ofSeconds(10), 2);
        jobs.submit("j", "input");
        var results = WorkflowRaces.run(12, i -> jobs.claim("j"));
        assertEquals(1, results.stream().filter(java.util.Optional::isPresent).count());
    }

    @Test void validatesInputsAndRejectsConflict() {
        var clock = new WorkflowClock();
        assertThrows(IllegalArgumentException.class, () -> new ImageJobs(clock, Duration.ZERO, 1));
        var jobs = new ImageJobs(clock, Duration.ofSeconds(1), 1);
        jobs.submit("j", "input");
        assertThrows(IllegalArgumentException.class, () -> jobs.submit("j", "other"));
        assertThrows(IllegalArgumentException.class, () -> jobs.claim("unknown"));
        jobs.claim("j");
        assertThrows(IllegalArgumentException.class, () -> jobs.complete("j", 0, "out"));
        clock.advance(Duration.ofSeconds(1));
        assertThrows(IllegalStateException.class, () -> jobs.complete("j", 1, "out"));
        assertTrue(jobs.claim("j").isEmpty());
        assertEquals(ImageJobs.State.FAILED, jobs.submit("j", "input").state());
    }
}
