package com.project.debtmanagementbackend.dto.response;

import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class DebtResponse {
    private Long id;

    private String contactName;
    private String contactPhone;

    private BigDecimal originalAmount; // Tiền gốc
    private BigDecimal remainingAmount; // Tiền còn lại

    private DebtType type;
    private DebtStatus status;

    private LocalDate startDate;
    private LocalDate dueDate;
    private String note;
}