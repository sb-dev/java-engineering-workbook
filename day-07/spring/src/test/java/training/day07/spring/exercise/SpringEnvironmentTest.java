package training.day07.spring.exercise;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import training.day07.spring.Day07Application;

@SpringBootTest(classes = Day07Application.class,
        properties = "spring.main.web-application-type=none")
class SpringEnvironmentTest {
    @Autowired ApplicationContext context;

    @Test
    void startsWithoutUnfinishedExerciseBeans() {
        assertThat(context).isNotNull();
    }
}
