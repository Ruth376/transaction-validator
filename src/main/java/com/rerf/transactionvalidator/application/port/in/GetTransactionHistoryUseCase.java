package com.rerf.transactionvalidator.application.port.in;

import com.rerf.transactionvalidator.domain.model.Transaction;

import java.util.List;

public interface GetTransactionHistoryUseCase {
    List<Transaction> getHistory(String accountId);
}
