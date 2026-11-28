package training.day08.spring.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateTransferRequest(@NotBlank String fromAccount, @NotBlank String toAccount,
                                    @Positive long amountMinor) {}
