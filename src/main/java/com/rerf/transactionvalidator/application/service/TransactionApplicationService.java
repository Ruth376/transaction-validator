package com.rerf.transactionvalidator.application.service;

import com.rerf.transactionvalidator.application.port.in.GetTransactionHistoryUseCase;
import com.rerf.transactionvalidator.application.port.in.SubmitTransactionUseCase;
import com.rerf.transactionvalidator.application.port.out.TransactionRepository;
import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.domain.model.ValidationResult;
import com.rerf.transactionvalidator.domain.service.FraudDetectionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionApplicationService implements SubmitTransactionUseCase, GetTransactionHistoryUseCase {

    private final TransactionRepository transactionRepository;
    private final FraudDetectionDomainService fraudDetectionDomainService;

    @Override
    public Transaction submit(String accountId, BigDecimal amount) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(2);
        long recentCount = transactionRepository.countByAccountIdAndCreatedAtAfter(accountId, since);

        Transaction transaction = new Transaction(accountId, amount);
        ValidationResult result = fraudDetectionDomainService.evaluate(amount, recentCount);
        transaction.applyResult(result);

        return transactionRepository.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getHistory(String accountId) {
        return transactionRepository.findByAccountId(accountId);
    }
}
