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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ContextConfiguration(classes = TransactionRepositoryTest.JpaSlice.class)
class TransactionRepositoryTest {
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
    void selectsStoredTransactionsByAccountNewestFirst() {
        Instant morning = Instant.parse("2026-11-05T09:00:00Z");
        Instant afternoon = Instant.parse("2026-11-05T15:00:00Z");
        entityManager.persist(new TransactionEntity("account-A", new BigDecimal("12.50"), morning));
        entityManager.persist(new TransactionEntity("account-B", new BigDecimal("99.00"), afternoon));
        entityManager.persist(new TransactionEntity("account-A", new BigDecimal("3.10"), afternoon));
        entityManager.flush();
        entityManager.clear();

        List<TransactionEntity> transactions = repository
                .findByAccountIdOrderByCreatedAtDesc("account-A");

        assertThat(transactions).extracting(TransactionEntity::getAmount)
                .containsExactly(new BigDecimal("3.10"), new BigDecimal("12.50"));
        assertThat(transactions).extracting(TransactionEntity::getAccountId)
                .containsOnly("account-A");

        // TODO: Add a case for an account with no saved transactions.
    }
}
