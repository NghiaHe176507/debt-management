package com.project.debtmanagementbackend.dto.response;

import com.project.debtmanagementbackend.entity.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private Long debtId;
    private BigDecimal amount;
    private TransactionType type;
    private LocalDateTime transactionDate;
    private String note;
    private String evidenceImage;
}