
package com.upi.disputeengine.bankrecord.repository;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankRecordRepository
        extends JpaRepository<BankRecord, Long> {

    List<BankRecord> findByTransaction_Id(Long transactionId);

    List<BankRecord> findByTransaction_TransactionId(String transactionId);
}