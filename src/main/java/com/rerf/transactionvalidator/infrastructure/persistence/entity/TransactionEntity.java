package com.rerf.transactionvalidator.infrastructure.persistence.entity;

import com.rerf.transactionvalidator.domain.model.TransactionStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String accountId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
