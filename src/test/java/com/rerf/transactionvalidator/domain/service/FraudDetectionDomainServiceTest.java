package com.rerf.transactionvalidator.domain.service;

import com.rerf.transactionvalidator.domain.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FraudDetectionDomainServiceTest {

    private FraudDetectionDomainService service;

    @BeforeEach
    void setUp() {
        service = new FraudDetectionDomainService();
    }

    @Test
    void evaluate_shouldApprove_whenAmountIsExactlyLimit() {
        ValidationResult result = service.evaluate(BigDecimal.valueOf(10_000), 0);

        assertThat(result.isApproved()).isTrue();
        assertThat(result.getRejectionReason()).isNull();
    }

    @Test
    void evaluate_shouldReject_whenAmountExceedsLimit() {
        ValidationResult result = service.evaluate(BigDecimal.valueOf(10_000.01), 0);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getRejectionReason()).isEqualTo("Amount exceeds maximum allowed limit");
    }

    @Test
    void evaluate_shouldApprove_whenFrequencyIsBelowLimit() {
        ValidationResult result = service.evaluate(BigDecimal.valueOf(100), 2);

        assertThat(result.isApproved()).isTrue();
    }

    @Test
    void evaluate_shouldReject_whenFrequencyReachesLimit() {
        ValidationResult result = service.evaluate(BigDecimal.valueOf(100), 3);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getRejectionReason()).isEqualTo("Transaction frequency limit exceeded");
    }

    @Test
    void evaluate_shouldRejectByAmount_whenBothRulesAreViolated() {
        // Regla 1 tiene prioridad sobre Regla 2
        ValidationResult result = service.evaluate(BigDecimal.valueOf(15_000), 5);

        assertThat(result.isApproved()).isFalse();
        assertThat(result.getRejectionReason()).isEqualTo("Amount exceeds maximum allowed limit");
    }
}
