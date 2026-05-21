package com.rerf.transactionvalidator.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Transaction {

    private final String id;
    private final String accountId;
    private final BigDecimal amount;
    private TransactionStatus status;
    private String rejectionReason;
    private final LocalDateTime createdAt;

    public Transaction(String accountId, BigDecimal amount) {
        this.id = UUID.randomUUID().toString();
        this.accountId = accountId;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }

    public Transaction(String id, String accountId, BigDecimal amount,
                       TransactionStatus status, String rejectionReason, LocalDateTime createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.amount = amount;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
    }

    public void applyResult(ValidationResult result) {
        this.status = result.isApproved() ? TransactionStatus.APPROVED : TransactionStatus.REJECTED;
        this.rejectionReason = result.getRejectionReason();
    }
}
