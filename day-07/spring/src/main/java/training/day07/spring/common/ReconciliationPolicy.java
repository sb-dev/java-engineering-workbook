package training.day07.spring.common;

import java.time.Duration;

/** Provided service. Configuration exercises only register this as a bean. */
public final class ReconciliationPolicy {
    private final int maxAttempts;
    private final Duration timeout;

    public ReconciliationPolicy(int maxAttempts, Duration timeout) {
        if (maxAttempts <= 0 || timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Invalid retry policy");
        }
        this.maxAttempts = maxAttempts;
        this.timeout = timeout;
    }

    /** Number of failed attempts so far. The next attempt is allowed if below the limit. */
    public boolean canRetry(int failedAttempts) {
        if (failedAttempts < 0) {
            throw new IllegalArgumentException("failedAttempts must not be negative");
        }
        return failedAttempts < maxAttempts;
    }

    public Duration timeout() {
        return timeout;
    }
}
