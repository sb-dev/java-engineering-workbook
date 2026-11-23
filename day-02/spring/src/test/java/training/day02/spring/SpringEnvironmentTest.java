package training.day02.spring;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SpringEnvironmentTest {
    @Test
    void suppliedSenderWorks() {
        // Confirms the fixture and test setup; not NotificationService.
        assertThat(new DemoMessageSender().send("samir", "hello"))
                .isEqualTo("sent:samir:hello");
    }
}
