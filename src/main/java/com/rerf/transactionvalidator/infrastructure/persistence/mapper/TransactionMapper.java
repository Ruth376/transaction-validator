package com.rerf.transactionvalidator.infrastructure.persistence.mapper;

import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TransactionMapper {

    public TransactionEntity toEntity(Transaction domain) {
        TransactionEntity entity = new TransactionEntity();
        entity.setId(domain.getId());
        entity.setAccountId(domain.getAccountId());
        entity.setAmount(domain.getAmount());
        entity.setStatus(domain.getStatus());
        entity.setRejectionReason(domain.getRejectionReason());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }

    public Transaction toDomain(TransactionEntity entity) {
        return new Transaction(
                entity.getId(),
                entity.getAccountId(),
                entity.getAmount(),
                entity.getStatus(),
                entity.getRejectionReason(),
                entity.getCreatedAt()
        );
    }

    public List<Transaction> toDomainList(List<TransactionEntity> entities) {
        return entities.stream().map(this::toDomain).collect(Collectors.toList());
    }
}
