package com.project.debtmanagementbackend.controller;

import com.project.debtmanagementbackend.dto.request.DebtRequest;
import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import com.project.debtmanagementbackend.service.DebtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/debts")
@RequiredArgsConstructor
public class DebtController {

    private final DebtService debtService;

    // API: Tạo khoản nợ mới
    // POST http://localhost:8080/api/v1/debts
    @PostMapping
    public ResponseEntity<DebtResponse> createDebt(@Valid @RequestBody DebtRequest request) {
        DebtResponse newDebt = debtService.createDebt(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newDebt);
    }

    // API: Lấy danh sách (có hỗ trợ filter)
    // GET http://localhost:8080/api/v1/debts?type=LOAN
    @GetMapping
    public ResponseEntity<List<DebtResponse>> getAllDebts(
            @RequestParam(required = false) DebtType type,
            @RequestParam(required = false) DebtStatus status
    ) {
        return ResponseEntity.ok(debtService.getAllDebts(type, status));
    }

    // API: Lấy chi tiết
    // GET http://localhost:8080/api/v1/debts/1
    @GetMapping("/{id}")
    public ResponseEntity<DebtResponse> getDebtById(@PathVariable Long id) {
        return ResponseEntity.ok(debtService.getDebtById(id));
    }
}