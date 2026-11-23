package training.day04.spring.exercise;

/** Add Jakarta validation annotations as described in exercise.md. */
public record TransferRequest(String accountId, long amountPence) {
}
