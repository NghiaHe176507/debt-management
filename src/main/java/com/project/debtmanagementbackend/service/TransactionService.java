package com.project.debtmanagementbackend.service;


import com.project.debtmanagementbackend.dto.request.TransactionRequest;
import com.project.debtmanagementbackend.dto.response.TransactionResponse;
import java.util.List;

public interface TransactionService {
    TransactionResponse createTransaction(TransactionRequest request);
    List<TransactionResponse> getTransactionsByDebtId(Long debtId);
}
