package training.day02.solution.spring;
import training.day02.spring.DemoMessageSender;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationsConfigReferenceCheck {
    @Test
    void springBuildsServiceBeanUsingSenderComponent() {
        try (var context = new AnnotationConfigApplicationContext(
                NotificationsConfig.class, DemoMessageSender.class)) {
            assertThat(context.getBean("notificationService"))
                    .isInstanceOf(NotificationService.class);
            assertThat(context.getBean(NotificationService.class).notify("r", "hello"))
                    .isEqualTo("sent:r:hello");
        }
    }
}
