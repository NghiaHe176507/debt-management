package com.project.debtmanagementbackend.repository;


import com.project.debtmanagementbackend.entity.Debt;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DebtRepository extends JpaRepository<Debt, Long> {

    List<Debt> findByUserId(Long userId);

    List<Debt> findByUserIdAndType(Long userId, DebtType type);

    List<Debt> findByUserIdAndStatus(Long userId, DebtStatus status);

    @Query("SELECT SUM(d.remainingAmount) FROM Debt d WHERE d.user.id = :userId AND d.type = 'LOAN' AND d.status != 'PAID'")
    BigDecimal sumTotalReceivable(@Param("userId") Long userId);

    @Query("SELECT SUM(d.remainingAmount) FROM Debt d WHERE d.user.id = :userId AND d.type = 'BORROW' AND d.status != 'PAID'")
    BigDecimal sumTotalPayable(@Param("userId") Long userId);
}
