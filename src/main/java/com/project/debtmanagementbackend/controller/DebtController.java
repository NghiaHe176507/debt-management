package com.project.debtmanagementbackend.controller;

import com.project.debtmanagementbackend.dto.request.DebtRequest;
import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import com.project.debtmanagementbackend.repository.DebtRepository;
import com.project.debtmanagementbackend.security.services.UserDetailsImpl;
import com.project.debtmanagementbackend.service.DebtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/debts")
@RequiredArgsConstructor
public class DebtController {

    private final DebtService debtService;
    private final DebtRepository debtRepository; // Tiêm vào để dùng cho Dashboard

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @PostMapping
    public ResponseEntity<DebtResponse> createDebt(@Valid @RequestBody DebtRequest request) {
        DebtResponse newDebt = debtService.createDebt(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newDebt);
    }

    // Cập nhật API GET để nhận thêm tham số lọc
    @GetMapping
    public ResponseEntity<List<DebtResponse>> getAllDebts(
            @RequestParam(required = false) DebtType type,
            @RequestParam(required = false) DebtStatus status,
            @RequestParam(required = false) Long contactId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        return ResponseEntity.ok(debtService.getAllDebts(type, status, contactId, categoryId, month, year));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DebtResponse> getDebtById(@PathVariable Long id) {
        return ResponseEntity.ok(debtService.getDebtById(id));
    }

    // Gộp luôn API Dashboard vào Controller này
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, BigDecimal>> getDashboardSummary() {
        Long userId = getCurrentUserId();

        BigDecimal receivable = debtRepository.sumTotalReceivable(userId);
        BigDecimal payable = debtRepository.sumTotalPayable(userId);

        Map<String, BigDecimal> response = new HashMap<>();
        response.put("totalReceivable", receivable != null ? receivable : BigDecimal.ZERO);
        response.put("totalPayable", payable != null ? payable : BigDecimal.ZERO);

        return ResponseEntity.ok(response);
    }
}