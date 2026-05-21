package com.rerf.transactionvalidator.application.service;

import com.rerf.transactionvalidator.application.port.out.TransactionRepository;
import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.domain.model.TransactionStatus;
import com.rerf.transactionvalidator.domain.model.ValidationResult;
import com.rerf.transactionvalidator.domain.service.FraudDetectionDomainService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionApplicationServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private FraudDetectionDomainService fraudDetectionDomainService;

    @InjectMocks
    private TransactionApplicationService service;

    private static final String ACCOUNT_ID = "account-001";
    private static final BigDecimal VALID_AMOUNT = BigDecimal.valueOf(500);

    @Test
    void submit_shouldReturnApprovedTransaction_whenRulesPass() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(fraudDetectionDomainService.evaluate(VALID_AMOUNT, 0L))
                .thenReturn(ValidationResult.approved());

        Transaction result = service.submit(ACCOUNT_ID, VALID_AMOUNT);

        assertThat(result.getStatus()).isEqualTo(TransactionStatus.APPROVED);
        assertThat(result.getRejectionReason()).isNull();
        assertThat(result.getAccountId()).isEqualTo(ACCOUNT_ID);
        assertThat(result.getAmount()).isEqualByComparingTo(VALID_AMOUNT);
    }

    @Test
    void submit_shouldReturnRejectedTransaction_whenAmountExceedsLimit() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        BigDecimal highAmount = BigDecimal.valueOf(15_000);
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(fraudDetectionDomainService.evaluate(highAmount, 0L))
                .thenReturn(ValidationResult.rejected("Amount exceeds maximum allowed limit"));

        Transaction result = service.submit(ACCOUNT_ID, highAmount);

        assertThat(result.getStatus()).isEqualTo(TransactionStatus.REJECTED);
        assertThat(result.getRejectionReason()).isEqualTo("Amount exceeds maximum allowed limit");
    }

    @Test
    void submit_shouldReturnRejectedTransaction_whenFrequencyLimitExceeded() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(3L);
        when(fraudDetectionDomainService.evaluate(VALID_AMOUNT, 3L))
                .thenReturn(ValidationResult.rejected("Transaction frequency limit exceeded"));

        Transaction result = service.submit(ACCOUNT_ID, VALID_AMOUNT);

        assertThat(result.getStatus()).isEqualTo(TransactionStatus.REJECTED);
        assertThat(result.getRejectionReason()).isEqualTo("Transaction frequency limit exceeded");
    }

    @Test
    void submit_shouldQueryRecentTransactions_withTwoMinuteWindow() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(fraudDetectionDomainService.evaluate(any(), anyLong()))
                .thenReturn(ValidationResult.approved());

        service.submit(ACCOUNT_ID, VALID_AMOUNT);

        ArgumentCaptor<LocalDateTime> sinceCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(transactionRepository).countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), sinceCaptor.capture());

        LocalDateTime since = sinceCaptor.getValue();
        assertThat(since).isCloseTo(LocalDateTime.now().minusMinutes(2),
                within(5, java.time.temporal.ChronoUnit.SECONDS));
    }

    @Test
    void submit_shouldCountTransactionsBeforeSaving() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(fraudDetectionDomainService.evaluate(any(), anyLong()))
                .thenReturn(ValidationResult.approved());

        service.submit(ACCOUNT_ID, VALID_AMOUNT);

        // El count debe ocurrir antes del save
        var inOrder = inOrder(transactionRepository);
        inOrder.verify(transactionRepository).countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any());
        inOrder.verify(transactionRepository).save(any());
    }

    @Test
    void submit_shouldPersistTransaction_afterEvaluation() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq(ACCOUNT_ID), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(fraudDetectionDomainService.evaluate(VALID_AMOUNT, 0L))
                .thenReturn(ValidationResult.approved());

        service.submit(ACCOUNT_ID, VALID_AMOUNT);

        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void getHistory_shouldReturnAllTransactionsForAccount() {
        List<Transaction> transactions = List.of(
                buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(200), TransactionStatus.APPROVED, null),
                buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(15_000), TransactionStatus.REJECTED, "Amount exceeds maximum allowed limit")
        );
        when(transactionRepository.findByAccountId(ACCOUNT_ID)).thenReturn(transactions);

        List<Transaction> result = service.getHistory(ACCOUNT_ID);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Transaction::getStatus)
                .containsExactly(TransactionStatus.APPROVED, TransactionStatus.REJECTED);
    }

    @Test
    void getHistory_shouldReturnEmptyList_whenAccountHasNoTransactions() {
        when(transactionRepository.findByAccountId(ACCOUNT_ID)).thenReturn(List.of());

        List<Transaction> result = service.getHistory(ACCOUNT_ID);

        assertThat(result).isEmpty();
    }

    private Transaction buildTransaction(String accountId, BigDecimal amount,
                                         TransactionStatus status, String rejectionReason) {
        return new Transaction("id-" + Math.random(), accountId, amount, status, rejectionReason, LocalDateTime.now());
    }
}
