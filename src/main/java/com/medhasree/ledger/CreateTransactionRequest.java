package com.medhasree.ledger;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreateTransactionRequest(
        @NotBlank String accountId,
        @Positive long amountCents,
        @NotNull @Pattern(regexp = "[A-Z]{3}", message = "must be a 3-letter currency code") String currency,
        @NotNull TransactionType type) {
}
