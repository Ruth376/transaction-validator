package com.rerf.transactionvalidator.infrastructure.persistence;

import com.rerf.transactionvalidator.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, String> {

    List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);

    @Query("SELECT COUNT(t) FROM TransactionEntity t WHERE t.accountId = :accountId AND t.createdAt > :since")
    long countByAccountIdAndCreatedAtAfter(@Param("accountId") String accountId, @Param("since") LocalDateTime since);
}
