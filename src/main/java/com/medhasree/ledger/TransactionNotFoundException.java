package com.medhasree.ledger;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(Long id) {
        super("Transaction " + id + " not found");
    }
}
