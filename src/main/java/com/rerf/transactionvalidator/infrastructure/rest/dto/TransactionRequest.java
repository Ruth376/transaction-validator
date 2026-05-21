package com.rerf.transactionvalidator.infrastructure.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Transaction submission request")
public class TransactionRequest {

    @Schema(description = "Account identifier", example = "cuenta-123")
    @NotBlank(message = "accountId is required")
    private String accountId;

    @Schema(description = "Amount to transact (positive, max 2 decimal places)", example = "500.00")
    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    @Digits(integer = 15, fraction = 2, message = "amount must have at most 2 decimal places")
    private BigDecimal amount;
}
