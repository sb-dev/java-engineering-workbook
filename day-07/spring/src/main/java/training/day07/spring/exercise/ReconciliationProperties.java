package training.day07.spring.exercise;

import java.time.Duration;

/** Exercise: add @ConfigurationProperties(prefix = "reconciliation") above this record. */
public record ReconciliationProperties(int maxAttempts, Duration timeout) {}
