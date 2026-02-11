package com.project.debtmanagementbackend.controller;

import com.project.debtmanagementbackend.dto.request.TransactionRequest;
import com.project.debtmanagementbackend.dto.response.TransactionResponse;
import com.project.debtmanagementbackend.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // API: Ghi giao dịch mới (Trả nợ / Vay thêm)
    // POST http://localhost:8080/api/v1/transactions
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // API: Xem lịch sử giao dịch của 1 khoản nợ
    // GET http://localhost:8080/api/v1/transactions/debt/1
    @GetMapping("/debt/{debtId}")
    public ResponseEntity<List<TransactionResponse>> getHistory(@PathVariable Long debtId) {
        return ResponseEntity.ok(transactionService.getTransactionsByDebtId(debtId));
    }
}