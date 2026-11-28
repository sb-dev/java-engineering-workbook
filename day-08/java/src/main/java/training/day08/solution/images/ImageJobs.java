package training.day08.solution.images;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A lease model in memory. A lease grants time-limited authority to finish work. */
public final class ImageJobs {
    public enum State { QUEUED, RUNNING, SUCCEEDED, FAILED }
    public record Job(String id, String inputKey, State state, int attempts,
                      Optional<Instant> leaseUntil, Optional<String> outputKey,
                      boolean notificationPending) { }
    private final Clock clock;
    private final Duration lease;
    private final int maxAttempts;
    private final Map<String, Job> jobs = new LinkedHashMap<>();

    public ImageJobs(Clock clock, Duration lease, int maxAttempts) {
        this.clock = Objects.requireNonNull(clock);
        this.lease = Objects.requireNonNull(lease);
        if (lease.isNegative() || lease.isZero() || maxAttempts <= 0) throw new IllegalArgumentException("invalid worker limits");
        this.maxAttempts = maxAttempts;
    }

    public synchronized Job submit(String id, String inputKey) {
        text(id); text(inputKey);
        Job old = jobs.get(id);
        if (old != null) {
            if (!old.inputKey().equals(inputKey)) throw new IllegalArgumentException("job ID conflict");
            return old;
        }
        Job job = new Job(id, inputKey, State.QUEUED, 0, Optional.empty(), Optional.empty(), false);
        jobs.put(id, job);
        return job;
    }

    public synchronized Optional<Job> claim(String id) {
        Job job = required(id);
        Instant now = clock.instant();
        if (job.state() == State.SUCCEEDED || job.state() == State.FAILED) return Optional.empty();
        if (job.state() == State.RUNNING && now.isBefore(job.leaseUntil().orElseThrow())) return Optional.empty();
        if (job.attempts() == maxAttempts) {
            jobs.put(id, idle(job, State.FAILED));
            return Optional.empty();
        }
        Instant deadline = now.plus(lease);
        Job claimed = new Job(id, job.inputKey(), State.RUNNING, job.attempts() + 1,
                Optional.of(deadline), Optional.empty(), false);
        jobs.put(id, claimed);
        return Optional.of(claimed);
    }

    public synchronized Job complete(String id, int attempt, String outputKey) {
        text(outputKey);
        Job job = required(id);
        if (job.state() == State.SUCCEEDED && job.attempts() == attempt && job.outputKey().orElseThrow().equals(outputKey)) return job;
        validLease(job, attempt);
        Job completed = new Job(id, job.inputKey(), State.SUCCEEDED, attempt, Optional.empty(), Optional.of(outputKey), true);
        jobs.put(id, completed);
        return completed;
    }

    public synchronized Job fail(String id, int attempt) {
        Job job = required(id);
        validLease(job, attempt);
        Job result = idle(job, attempt == maxAttempts ? State.FAILED : State.QUEUED);
        jobs.put(id, result);
        return result;
    }

    public synchronized List<Job> pendingNotifications() {
        return jobs.values().stream().filter(Job::notificationPending).toList();
    }

    public synchronized Job acknowledgeNotification(String id) {
        Job job = required(id);
        if (job.state() != State.SUCCEEDED) throw new IllegalStateException("job has not succeeded");
        Job result = new Job(id, job.inputKey(), job.state(), job.attempts(), job.leaseUntil(), job.outputKey(), false);
        jobs.put(id, result);
        return result;
    }

    private Job required(String id) {
        text(id);
        Job job = jobs.get(id);
        if (job == null) throw new IllegalArgumentException("unknown job");
        return job;
    }

    private void validLease(Job job, int attempt) {
        if (attempt <= 0) throw new IllegalArgumentException("attempt must be positive");
        if (job.state() != State.RUNNING || job.attempts() != attempt || !clock.instant().isBefore(job.leaseUntil().orElseThrow())) {
            throw new IllegalStateException("claim is no longer valid");
        }
    }

    private static Job idle(Job job, State state) {
        return new Job(job.id(), job.inputKey(), state, job.attempts(), Optional.empty(), Optional.empty(), false);
    }

    private static void text(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("blank value");
    }
}
