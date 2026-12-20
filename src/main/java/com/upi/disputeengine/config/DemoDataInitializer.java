
package com.upi.disputeengine.config;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import com.upi.disputeengine.bankrecord.repository.BankRecordRepository;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner seedDemoData(
            TransactionRepository transactionRepository,
            BankRecordRepository bankRecordRepository) {

        return args -> {
            if (transactionRepository.count() > 0) {
                return;
            }

            LocalDateTime now = LocalDateTime.now();

            // Transaction 1: payer debited, receiver not credited
            Transaction mismatch = new Transaction();
            mismatch.setTransactionId("UPI-DEMO-001");
            mismatch.setPayerAccount("DEMO-PAYER-001");
            mismatch.setReceiverAccount("DEMO-RECEIVER-001");
            mismatch.setAmount(new BigDecimal("500.00"));
            mismatch.setStatus("SUCCESS");
            mismatch.setTransactionTime(now.minusMinutes(10));

            mismatch = transactionRepository.save(mismatch);

            saveRecord(bankRecordRepository, mismatch,
                    "DEMO-PAYER-BANK", "PAYER", "DEBITED", now);

            saveRecord(bankRecordRepository, mismatch,
                    "DEMO-RECEIVER-BANK", "RECEIVER", "NOT_CREDITED", now);

            // Transaction 2: successful payment, no dispute expected
            Transaction successful = new Transaction();
            successful.setTransactionId("UPI-DEMO-002");
            successful.setPayerAccount("DEMO-PAYER-002");
            successful.setReceiverAccount("DEMO-RECEIVER-002");
            successful.setAmount(new BigDecimal("1200.00"));
            successful.setStatus("SUCCESS");
            successful.setTransactionTime(now.minusMinutes(5));

            successful = transactionRepository.save(successful);

            saveRecord(bankRecordRepository, successful,
                    "DEMO-PAYER-BANK", "PAYER", "DEBITED", now);

            saveRecord(bankRecordRepository, successful,
                    "DEMO-RECEIVER-BANK", "RECEIVER", "CREDITED", now);

            System.out.println("DisputeFlow demo transactions seeded.");
        };
    }

    private void saveRecord(
            BankRecordRepository repository,
            Transaction transaction,
            String bankName,
            String recordType,
            String status,
            LocalDateTime recordedAt) {

        BankRecord record = new BankRecord();
        record.setTransaction(transaction);
        record.setBankName(bankName);
        record.setRecordType(recordType);
        record.setReportedStatus(status);
        record.setReportedAmount(transaction.getAmount());
        record.setRecordedAt(recordedAt);

        repository.save(record);
    }
}
