package training.day04.spring.solution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TransferRequest(@NotBlank String accountId, @Positive long amountPence) {
}
