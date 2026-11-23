package training.day03.common;

/** A transaction amount is stored as a signed number of pence. */
public record Transaction(String transactionId, String accountId, long amountPence) {
}
