package com.rerf.transactionvalidator.application.port.out;

import com.rerf.transactionvalidator.domain.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    List<Transaction> findByAccountId(String accountId);
    long countByAccountIdAndCreatedAtAfter(String accountId, LocalDateTime since);
}
