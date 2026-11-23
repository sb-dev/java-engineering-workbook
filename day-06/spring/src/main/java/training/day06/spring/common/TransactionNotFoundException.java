package training.day06.spring.common;

public final class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String id) {
        super("No transaction exists for " + id);
    }
}
