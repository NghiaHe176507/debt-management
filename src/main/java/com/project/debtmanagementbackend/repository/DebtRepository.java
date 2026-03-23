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

    @Query("SELECT d FROM Debt d WHERE d.user.id = :userId " +
            "AND (:type IS NULL OR d.type = :type) " +
            "AND (:status IS NULL OR d.status = :status) " +
            "AND (:contactId IS NULL OR d.contact.id = :contactId) " +
            "AND (:categoryId IS NULL OR d.category.id = :categoryId) " +
            "AND (:month IS NULL OR EXTRACT(MONTH FROM d.startDate) = :month) " +
            "AND (:year IS NULL OR EXTRACT(YEAR FROM d.startDate) = :year) " +
            "ORDER BY d.startDate DESC")
    List<Debt> findWithAdvancedFilters(
            @Param("userId") Long userId,
            @Param("type") DebtType type,
            @Param("status") DebtStatus status,
            @Param("contactId") Long contactId,
            @Param("categoryId") Long categoryId,
            @Param("month") Integer month,
            @Param("year") Integer year
    );

    @Query("SELECT SUM(d.remainingAmount) FROM Debt d WHERE d.user.id = :userId AND d.type = 'LOAN' AND d.status != 'PAID'")
    BigDecimal sumTotalReceivable(@Param("userId") Long userId);

    @Query("SELECT SUM(d.remainingAmount) FROM Debt d WHERE d.user.id = :userId AND d.type = 'BORROW' AND d.status != 'PAID'")
    BigDecimal sumTotalPayable(@Param("userId") Long userId);
}