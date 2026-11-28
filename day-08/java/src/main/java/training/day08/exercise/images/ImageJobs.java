package training.day08.exercise.images;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class ImageJobs {
    public enum State { QUEUED, RUNNING, SUCCEEDED, FAILED }
    public record Job(String id, String inputKey, State state, int attempts,
                      Optional<Instant> leaseUntil, Optional<String> outputKey,
                      boolean notificationPending) { }
    public ImageJobs(Clock clock, Duration lease, int maxAttempts) {
        throw new UnsupportedOperationException("TODO B14");
    }
    public Job submit(String id, String inputKey) {
        throw new UnsupportedOperationException("TODO B14");
    }
    public Optional<Job> claim(String id) {
        throw new UnsupportedOperationException("TODO B14");
    }
    public Job complete(String id, int attempt, String outputKey) {
        throw new UnsupportedOperationException("TODO B14");
    }
    public Job fail(String id, int attempt) {
        throw new UnsupportedOperationException("TODO B14");
    }
    public List<Job> pendingNotifications() {
        throw new UnsupportedOperationException("TODO B14");
    }
    public Job acknowledgeNotification(String id) {
        throw new UnsupportedOperationException("TODO B14");
    }
}
