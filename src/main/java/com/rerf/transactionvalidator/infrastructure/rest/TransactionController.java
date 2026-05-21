package com.rerf.transactionvalidator.infrastructure.rest;

import com.rerf.transactionvalidator.application.port.in.GetTransactionHistoryUseCase;
import com.rerf.transactionvalidator.application.port.in.SubmitTransactionUseCase;
import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.infrastructure.rest.dto.TransactionRequest;
import com.rerf.transactionvalidator.infrastructure.rest.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Transactions", description = "Submit transactions and query account history")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {

    private final SubmitTransactionUseCase submitUseCase;
    private final GetTransactionHistoryUseCase historyUseCase;

    @Operation(
            summary = "Submit a transaction",
            description = "Applies fraud-detection rules and persists the result. Always returns 201 with status APPROVED or REJECTED."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction processed"),
            @ApiResponse(responseCode = "400", description = "Validation error (accountId blank, amount missing or ≤ 0)")
    })
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> submit(@RequestBody @Valid TransactionRequest request) {
        Transaction transaction = submitUseCase.submit(request.getAccountId(), request.getAmount());
        return ResponseEntity.status(HttpStatus.CREATED).body(TransactionResponse.from(transaction));
    }

    @Operation(
            summary = "Get account transaction history",
            description = "Returns all transactions for the account ordered newest-first. Empty list if no history."
    )
    @ApiResponse(responseCode = "200", description = "Transaction list")
    @GetMapping("/accounts/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>> getHistory(@PathVariable String accountId) {
        List<TransactionResponse> responses = historyUseCase.getHistory(accountId)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
