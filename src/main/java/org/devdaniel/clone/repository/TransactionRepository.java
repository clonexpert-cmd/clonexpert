package org.devdaniel.clone.repository;

import org.devdaniel.clone.entity.Transaction;
import org.devdaniel.clone.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByProfileIdOrderByCreatedAtDesc(UUID profileId);
    List<Transaction> findAllByOrderByCreatedAtDesc();
    List<Transaction> findByStatus(TransactionStatus status);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.status = 'PAID'")
    Long sumTotalPaidAmount();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'PAID'")
    Long countPaidTransactions();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'PENDING'")
    Long countPendingTransactions();
}
