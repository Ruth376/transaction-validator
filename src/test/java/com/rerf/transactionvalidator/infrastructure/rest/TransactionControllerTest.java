package com.rerf.transactionvalidator.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rerf.transactionvalidator.application.port.in.GetTransactionHistoryUseCase;
import com.rerf.transactionvalidator.application.port.in.SubmitTransactionUseCase;
import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.domain.model.TransactionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SubmitTransactionUseCase submitUseCase;

    @MockitoBean
    private GetTransactionHistoryUseCase historyUseCase;

    private static final String ACCOUNT_ID = "account-001";

    @Test
    void postTransaction_shouldReturn201_whenTransactionIsApproved() throws Exception {
        Transaction approved = buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(500), TransactionStatus.APPROVED, null);
        when(submitUseCase.submit(eq(ACCOUNT_ID), any(BigDecimal.class))).thenReturn(approved);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("accountId", ACCOUNT_ID, "amount", 500))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.accountId").value(ACCOUNT_ID))
                .andExpect(jsonPath("$.rejectionReason").doesNotExist());
    }

    @Test
    void postTransaction_shouldReturn201_whenTransactionIsRejected() throws Exception {
        Transaction rejected = buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(15_000),
                TransactionStatus.REJECTED, "Amount exceeds maximum allowed limit");
        when(submitUseCase.submit(eq(ACCOUNT_ID), any(BigDecimal.class))).thenReturn(rejected);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("accountId", ACCOUNT_ID, "amount", 15000))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Amount exceeds maximum allowed limit"));
    }

    @Test
    void postTransaction_shouldReturn400_whenAccountIdIsBlank() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("accountId", "", "amount", 100))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.accountId").exists());
    }

    @Test
    void postTransaction_shouldReturn400_whenAmountIsMissing() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"account-001\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void postTransaction_shouldReturn400_whenAmountIsZero() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("accountId", ACCOUNT_ID, "amount", 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void getHistory_shouldReturn200_withTransactionList() throws Exception {
        List<Transaction> history = List.of(
                buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(200), TransactionStatus.APPROVED, null),
                buildTransaction(ACCOUNT_ID, BigDecimal.valueOf(15_000), TransactionStatus.REJECTED,
                        "Amount exceeds maximum allowed limit")
        );
        when(historyUseCase.getHistory(ACCOUNT_ID)).thenReturn(history);

        mockMvc.perform(get("/api/accounts/{accountId}/transactions", ACCOUNT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("APPROVED"))
                .andExpect(jsonPath("$[1].status").value("REJECTED"))
                .andExpect(jsonPath("$[1].rejectionReason").value("Amount exceeds maximum allowed limit"));
    }

    @Test
    void getHistory_shouldReturn200_withEmptyList_whenNoTransactions() throws Exception {
        when(historyUseCase.getHistory(ACCOUNT_ID)).thenReturn(List.of());

        mockMvc.perform(get("/api/accounts/{accountId}/transactions", ACCOUNT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private Transaction buildTransaction(String accountId, BigDecimal amount,
                                          TransactionStatus status, String rejectionReason) {
        return new Transaction("test-id", accountId, amount, status, rejectionReason, LocalDateTime.now());
    }
}
