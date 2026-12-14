package com.medhasree.ledger;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    /** Result of a create call; created is false when an existing transaction was replayed. */
    public record CreateResult(Transaction transaction, boolean created) { }

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public CreateResult create(String idempotencyKey, CreateTransactionRequest req) {
        var existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return new CreateResult(existing.get(), false);
        }
        try {
            Transaction saved = repository.saveAndFlush(new Transaction(
                    idempotencyKey, req.accountId(), req.amountCents(), req.currency(), req.type()));
            return new CreateResult(saved, true);
        } catch (DataIntegrityViolationException e) {
            // A concurrent request with the same key won the race; return its result.
            return new CreateResult(repository.findByIdempotencyKey(idempotencyKey).orElseThrow(), false);
        }
    }

    public Transaction get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TransactionNotFoundException(id));
    }

    public List<Transaction> listForAccount(String accountId) {
        return repository.findByAccountIdOrderByCreatedAtAsc(accountId);
    }

    public long balanceCents(String accountId) {
        return listForAccount(accountId).stream()
                .mapToLong(t -> t.getType() == TransactionType.CREDIT ? t.getAmountCents() : -t.getAmountCents())
                .sum();
    }
}
