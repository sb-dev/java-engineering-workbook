package training.day05.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import training.day05.common.TransactionEntity;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ContextConfiguration(classes = SetupTest.JpaSlice.class)
class SetupTest {
    @SpringBootConfiguration
    @EntityScan(basePackageClasses = TransactionEntity.class)
    @EnableJpaRepositories(basePackageClasses = TransactionRepository.class)
    static class JpaSlice {
    }

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesAndReloadsARecord() {
        TransactionEntity record = repository.save(new TransactionEntity(
                "account-A", new BigDecimal("5.25"), Instant.parse("2026-11-05T12:00:00Z")));
        entityManager.flush();
        entityManager.clear();

        TransactionEntity reloaded = entityManager.find(TransactionEntity.class, record.getId());
        assertThat(reloaded).isNotNull();
        assertThat(reloaded.getAmount()).isEqualByComparingTo("5.25");
        assertThat(reloaded.getAccountId()).isEqualTo("account-A");
    }
}
