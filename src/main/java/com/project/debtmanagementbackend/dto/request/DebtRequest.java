package com.project.debtmanagementbackend.dto.request;


import com.project.debtmanagementbackend.entity.enums.DebtType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data 
public class DebtRequest {

    @NotNull(message = "Vui lòng chọn người trong danh bạ")
    private Long contactId; // Chỉ nhận ID, không nhận cả object Contact

    @NotNull(message = "Số tiền không được để trống")
    @Min(value = 1000, message = "Số tiền tối thiểu là 1000")
    private BigDecimal amount;

    @NotNull(message = "Loại nợ là bắt buộc (LOAN/BORROW)")
    private DebtType type;

    private LocalDate startDate; // Nếu null sẽ lấy ngày hiện tại
    private LocalDate dueDate;
    private String note;
}