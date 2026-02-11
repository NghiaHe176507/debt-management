package com.project.debtmanagementbackend.dto.request;


import com.project.debtmanagementbackend.entity.enums.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionRequest {
    @NotNull(message = "Khoản nợ không được để trống")
    private Long debtId;

    @NotNull(message = "Số tiền giao dịch không được để trống")
    @Min(value = 1000, message = "Số tiền tối thiểu là 1000")
    private BigDecimal amount;

    @NotNull(message = "Loại giao dịch là bắt buộc (REPAYMENT/INCREASE)")
    private TransactionType type;

    private String note;

    // Cho phép user chọn ngày giao dịch trong quá khứ (nếu quên nhập)
    // Nếu null sẽ lấy giờ hiện tại
    private LocalDateTime transactionDate;
}
