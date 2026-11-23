package training.day07.spring.solution;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "reconciliation")
public record ReconciliationProperties(int maxAttempts, Duration timeout) {}
