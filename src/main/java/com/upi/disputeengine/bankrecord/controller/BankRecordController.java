
package com.upi.disputeengine.bankrecord.controller;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import com.upi.disputeengine.bankrecord.service.BankRecordService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank-records")
public class BankRecordController {

    private final BankRecordService bankRecordService;

    public BankRecordController(BankRecordService bankRecordService) {
        this.bankRecordService = bankRecordService;
    }

    @PostMapping("/{transactionId}")
    @ResponseStatus(HttpStatus.CREATED)
    public BankRecord createBankRecord(
            @PathVariable String transactionId,
            @RequestBody BankRecord bankRecord) {

        return bankRecordService.createBankRecord(
                transactionId, bankRecord);
    }

    @GetMapping("/{transactionId}")
    public List<BankRecord> getBankRecords(
            @PathVariable String transactionId) {

        return bankRecordService.getRecordsByTransaction(
                transactionId);
    }
}
