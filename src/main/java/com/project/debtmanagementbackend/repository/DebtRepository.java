package com.project.debtmanagementbackend.repository;


import com.project.debtmanagementbackend.entity.Debt;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DebtRepository extends JpaRepository<Debt, Long> {

    List<Debt> findByUserId(Long userId);

    List<Debt> findByUserIdAndType(Long userId, DebtType type);

    List<Debt> findByUserIdAndStatus(Long userId, DebtStatus status);
}
