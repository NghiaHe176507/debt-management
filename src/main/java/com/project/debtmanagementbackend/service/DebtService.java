package com.project.debtmanagementbackend.service;


import com.project.debtmanagementbackend.dto.request.DebtRequest;
import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;

import java.util.List;

public interface DebtService {
    // Tạo khoản nợ mới
    DebtResponse createDebt(DebtRequest request);

    // Lấy danh sách nợ (có thể lọc theo type hoặc status)
    List<DebtResponse> getAllDebts(DebtType type, DebtStatus status);

    // Lấy chi tiết 1 khoản nợ
    DebtResponse getDebtById(Long id);

    List<DebtResponse> getAllDebts(DebtType type, DebtStatus status, Long contactId, Long categoryId, Integer month, Integer year);
}