package com.rerf.transactionvalidator.infrastructure.persistence;

import com.rerf.transactionvalidator.application.port.out.TransactionRepository;
import com.rerf.transactionvalidator.domain.model.Transaction;
import com.rerf.transactionvalidator.infrastructure.persistence.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TransactionPersistenceAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;
    private final TransactionMapper mapper;

    @Override
    public Transaction save(Transaction transaction) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(transaction)));
    }

    @Override
    public List<Transaction> findByAccountId(String accountId) {
        return mapper.toDomainList(jpaRepository.findByAccountIdOrderByCreatedAtDesc(accountId));
    }

    @Override
    public long countByAccountIdAndCreatedAtAfter(String accountId, LocalDateTime since) {
        return jpaRepository.countByAccountIdAndCreatedAtAfter(accountId, since);
    }
}
