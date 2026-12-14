package com.medhasree.ledger;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "transactions",
       uniqueConstraints = @UniqueConstraint(columnNames = "idempotencyKey"))
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String idempotencyKey;

    @Column(nullable = false)
    private String accountId;

    @Column(nullable = false)
    private long amountCents;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Transaction() { }

    public Transaction(String idempotencyKey, String accountId, long amountCents,
                       String currency, TransactionType type) {
        this.idempotencyKey = idempotencyKey;
        this.accountId = accountId;
        this.amountCents = amountCents;
        this.currency = currency;
        this.type = type;
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getAccountId() { return accountId; }
    public long getAmountCents() { return amountCents; }
    public String getCurrency() { return currency; }
    public TransactionType getType() { return type; }
    public Instant getCreatedAt() { return createdAt; }
}
