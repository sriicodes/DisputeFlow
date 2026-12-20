package com.upi.disputeengine.transaction.repository;

import com.upi.disputeengine.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    boolean existsByTransactionId(String transactionId);

    List<Transaction> findAllByOrderByTransactionTimeAsc();
}
