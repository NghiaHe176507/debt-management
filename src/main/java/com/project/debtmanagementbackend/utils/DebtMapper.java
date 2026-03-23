package com.project.debtmanagementbackend.utils;

import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.Debt;
import org.springframework.stereotype.Component;

@Component
public class DebtMapper {

    public DebtResponse toResponse(Debt debt) {
        if (debt == null) return null;

        return DebtResponse.builder()
                .id(debt.getId())
                .contactName(debt.getContact().getName())
                .contactPhone(debt.getContact().getPhone())
                // Ánh xạ Category an toàn (vì category có thể null)
                .categoryName(debt.getCategory() != null ? debt.getCategory().getName() : null)
                .originalAmount(debt.getAmount())
                .remainingAmount(debt.getRemainingAmount())
                .type(debt.getType())
                .status(debt.getStatus())
                .startDate(debt.getStartDate())
                .dueDate(debt.getDueDate())
                .note(debt.getNote())
                .build();
    }
}