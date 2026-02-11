package com.project.debtmanagementbackend.repository;

import com.project.debtmanagementbackend.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByDebtIdOrderByTransactionDateDesc(Long debtId);
}