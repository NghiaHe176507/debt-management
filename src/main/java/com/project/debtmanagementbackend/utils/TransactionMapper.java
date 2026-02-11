package com.project.debtmanagementbackend.utils;

import com.project.debtmanagementbackend.dto.response.TransactionResponse;
import com.project.debtmanagementbackend.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) return null;

        return TransactionResponse.builder()
                .id(transaction.getId())
                .debtId(transaction.getDebt().getId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .transactionDate(transaction.getTransactionDate())
                .note(transaction.getNote())
                .evidenceImage(transaction.getEvidenceImage())
                .build();
    }
}