package com.rerf.transactionvalidator.domain.service;

import com.rerf.transactionvalidator.domain.model.ValidationResult;

import java.math.BigDecimal;

public class FraudDetectionDomainService {

    private static final BigDecimal MAX_AMOUNT = BigDecimal.valueOf(10_000);
    private static final long MAX_TRANSACTIONS_PER_WINDOW = 3;

    public ValidationResult evaluate(BigDecimal amount, long recentTransactionCount) {
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            return ValidationResult.rejected("Amount exceeds maximum allowed limit");
        }
        if (recentTransactionCount >= MAX_TRANSACTIONS_PER_WINDOW) {
            return ValidationResult.rejected("Transaction frequency limit exceeded");
        }
        return ValidationResult.approved();
    }
}
