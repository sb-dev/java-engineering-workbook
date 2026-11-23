package training.day07.spring.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import training.day07.spring.Day07Application;
import training.day07.spring.common.ReconciliationPolicy;

@ActiveProfiles("reference")
@SpringBootTest(classes = Day07Application.class,
        properties = "spring.main.web-application-type=none")
class ReconciliationReferenceCheck {
    @Autowired ReconciliationProperties properties;
    @Autowired ReconciliationPolicy policy;

    @Test
    void bindsConfigurationFromApplicationProperties() {
        assertThat(properties.maxAttempts()).isEqualTo(3);
        assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(2));
    }

    @Test
    void appliesInjectedLimits() {
        assertThat(policy.canRetry(0)).isTrue();
        assertThat(policy.canRetry(2)).isTrue();
        assertThat(policy.canRetry(3)).isFalse();
        assertThat(policy.timeout()).isEqualTo(Duration.ofSeconds(2));
        assertThatThrownBy(() -> policy.canRetry(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
