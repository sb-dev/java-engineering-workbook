package training.day05.exercise;

import org.springframework.data.jpa.repository.JpaRepository;
import training.day05.common.TransactionEntity;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    // Replace this temporary default method with a Spring Data JPA query declaration.
    default List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId) {
        throw new UnsupportedOperationException("Declare the query method in exercise.md");
    }
}
