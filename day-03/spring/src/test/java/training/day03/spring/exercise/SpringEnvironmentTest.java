package training.day03.spring.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import training.day03.spring.shared.AccountLookup;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SpringEnvironmentTest {
    @Autowired
    private AccountLookup lookup;

    @Test
    void suppliedLookupBeanIsAvailable() {
        assertThat(AccountLookup.class.isInterface()).isTrue();
        assertThat(AccountLookup.class.getDeclaredMethods()).hasSize(1);
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat(lookup.findLabel("A1")).isEqualTo("demo-A1");
    }
}
