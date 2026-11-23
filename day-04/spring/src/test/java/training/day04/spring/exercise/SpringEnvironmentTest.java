package training.day04.spring.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import training.day04.spring.shared.TransferService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SpringEnvironmentTest {
    @Autowired
    private TransferService service;

    @Test
    void suppliedServiceBeanIsAvailable() {
        assertThat(service.create("A1", 250L)).isEqualTo("demo-A1");
    }
}
