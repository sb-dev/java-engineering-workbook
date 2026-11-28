package training.day08.spring.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import training.day08.spring.Day08Application;
import training.day08.spring.common.TransferService;
import training.day08.spring.solution.ReferenceTransferController;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(classes=Day08Application.class)
class SpringEnvironmentTest {
    @Autowired ApplicationContext context;
    @Test void defaultContextHasOnlyTheLearnerControllerAndItsService() {
        assertThat(context.getBeansOfType(ExerciseTransferController.class)).hasSize(1);
        assertThat(context.getBeansOfType(TransferService.class)).hasSize(1);
        assertThat(context.getBeansOfType(ReferenceTransferController.class)).isEmpty();
    }
}
