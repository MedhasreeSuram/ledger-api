package com.medhasree.ledger;

import java.time.Instant;

public record TransactionResponse(Long id, String accountId, long amountCents,
                                  String currency, TransactionType type, Instant createdAt) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getAccountId(), t.getAmountCents(),
                t.getCurrency(), t.getType(), t.getCreatedAt());
    }
}
