package com.rerf.transactionvalidator.infrastructure.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rerf.transactionvalidator.domain.model.Transaction;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Schema(description = "Transaction result")
public class TransactionResponse {

    private String id;
    private String accountId;
    private BigDecimal amount;

    @Schema(allowableValues = {"APPROVED", "REJECTED"})
    private String status;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Present only when status is REJECTED")
    private String rejectionReason;

    private LocalDateTime createdAt;

    public static TransactionResponse from(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.id = transaction.getId();
        response.accountId = transaction.getAccountId();
        response.amount = transaction.getAmount();
        response.status = transaction.getStatus().name();
        response.rejectionReason = transaction.getRejectionReason();
        response.createdAt = transaction.getCreatedAt();
        return response;
    }
}
