package training.day05.solution;

import org.springframework.data.jpa.repository.JpaRepository;
import training.day05.common.TransactionEntity;

import java.util.List;

public interface ReferenceTransactionRepository extends JpaRepository<TransactionEntity, Long> {
    List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);
}
