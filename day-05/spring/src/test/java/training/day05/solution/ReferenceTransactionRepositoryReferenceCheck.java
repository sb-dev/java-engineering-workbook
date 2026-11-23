package training.day05.solution;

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
@ContextConfiguration(classes = ReferenceTransactionRepositoryReferenceCheck.JpaSlice.class)
class ReferenceTransactionRepositoryReferenceCheck {
    @SpringBootConfiguration
    @EntityScan(basePackageClasses = TransactionEntity.class)
    @EnableJpaRepositories(basePackageClasses = ReferenceTransactionRepository.class)
    static class JpaSlice {
    }

    @Autowired
    private ReferenceTransactionRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void queriesDatabaseRowsByAccountAndSortsByTimestamp() {
        Instant early = Instant.parse("2026-11-05T08:00:00Z");
        Instant late = Instant.parse("2026-11-05T19:00:00Z");
        entityManager.persist(new TransactionEntity("A", new BigDecimal("10.00"), early));
        entityManager.persist(new TransactionEntity("B", new BigDecimal("12.00"), late));
        entityManager.persist(new TransactionEntity("A", new BigDecimal("20.00"), late));
        entityManager.flush();
        entityManager.clear();

        List<TransactionEntity> found = repository.findByAccountIdOrderByCreatedAtDesc("A");
        assertThat(found).extracting(TransactionEntity::getAmount)
                .containsExactly(new BigDecimal("20.00"), new BigDecimal("10.00"));
        assertThat(found).extracting(TransactionEntity::getAccountId)
                .containsOnly("A");
        assertThat(found).allSatisfy(transaction -> assertThat(transaction.getId()).isPositive());
    }

    @Test
    void returnsEmptyListForUnknownAccount() {
        entityManager.persist(new TransactionEntity("A", new BigDecimal("1.00"), Instant.EPOCH));
        entityManager.flush();
        entityManager.clear();
        assertThat(repository.findByAccountIdOrderByCreatedAtDesc("not-found")).isEmpty();
    }
}
