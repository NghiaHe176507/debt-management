package com.project.debtmanagementbackend.entity;

import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "debts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Debt extends BaseEntity {

    @Column(nullable = false, precision = 15, scale = 2) // Định dạng tiền tệ
    private BigDecimal amount; // Tiền gốc

    @Column(name = "remaining_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal remainingAmount; // Tiền còn lại

    @Enumerated(EnumType.STRING) // Lưu Enum dưới dạng String trong DB (dễ đọc)
    @Column(nullable = false)
    private DebtType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default // Giá trị mặc định khi dùng Builder
    private DebtStatus status = DebtStatus.UNPAID;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    private String note;

    // Quan hệ với User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Quan hệ với Contact
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id", nullable = false)
    private Contact contact;
}
