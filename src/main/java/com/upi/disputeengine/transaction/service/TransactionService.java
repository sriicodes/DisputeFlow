package com.upi.disputeengine.transaction.service;

import com.upi.disputeengine.common.exception.ConflictException;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction createTransaction(Transaction transaction) {

        if (transactionRepository.existsByTransactionId(
                transaction.getTransactionId())) {

            throw new ConflictException(
                    "Transaction ID already exists."
            );
        }

        return transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}