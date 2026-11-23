package training.day06.spring.common;

import org.springframework.stereotype.Service;

/** A working demo collaborator so the application can start without a database. */
@Service
public final class DemoTransactionService implements TransactionService {
    @Override
    public TransactionRecord findById(String id) {
        if (id == null || !id.matches("txn-[0-9]{3}")) {
            throw new IllegalArgumentException("Invalid transaction ID: " + id);
        }
        if (!"txn-001".equals(id)) {
            throw new TransactionNotFoundException(id);
        }
        return new TransactionRecord("txn-001", "account-A", 450L);
    }
}
