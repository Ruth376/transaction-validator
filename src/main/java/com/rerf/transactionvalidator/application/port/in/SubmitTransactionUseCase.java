package com.rerf.transactionvalidator.application.port.in;

import com.rerf.transactionvalidator.domain.model.Transaction;

import java.math.BigDecimal;

public interface SubmitTransactionUseCase {
    Transaction submit(String accountId, BigDecimal amount);
}
