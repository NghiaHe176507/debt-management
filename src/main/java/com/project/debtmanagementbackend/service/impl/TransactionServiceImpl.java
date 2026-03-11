package com.project.debtmanagementbackend.service.impl;

import com.project.debtmanagementbackend.dto.request.TransactionRequest;
import com.project.debtmanagementbackend.dto.response.TransactionResponse;
import com.project.debtmanagementbackend.entity.Debt;
import com.project.debtmanagementbackend.entity.Transaction;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.TransactionType;
import com.project.debtmanagementbackend.exception.ResourceNotFoundException;
import com.project.debtmanagementbackend.repository.DebtRepository;
import com.project.debtmanagementbackend.repository.TransactionRepository;
import com.project.debtmanagementbackend.security.services.UserDetailsImpl;
import com.project.debtmanagementbackend.service.TransactionService;
import com.project.debtmanagementbackend.utils.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final DebtRepository debtRepository;
    private final TransactionMapper transactionMapper;

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @Override
    @Transactional // QUAN TRỌNG: Đảm bảo tính toàn vẹn (ACID)
    public TransactionResponse createTransaction(TransactionRequest request) {
        // 1. Tìm khoản nợ
        Debt debt = debtRepository.findById(request.getDebtId())
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));

        // 2. Security Check (Không cho người lạ trả nợ hộ user khác nếu chưa có auth)
        if (!debt.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Access Denied");
        }

        // 3. Xử lý Logic dựa trên loại giao dịch
        BigDecimal amount = request.getAmount();

        if (request.getType() == TransactionType.REPAYMENT) {
            handleRepayment(debt, amount);
        } else if (request.getType() == TransactionType.INCREASE) {
            handleIncrease(debt, amount);
        }

        // 4. Lưu Transaction
        Transaction transaction = Transaction.builder()
                .debt(debt)
                .amount(amount)
                .type(request.getType())
                .transactionDate(request.getTransactionDate() != null ? request.getTransactionDate() : LocalDateTime.now())
                .note(request.getNote())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        // 5. Lưu Debt (đã bị thay đổi số dư ở bước 3)
        debtRepository.save(debt);

        return transactionMapper.toResponse(savedTransaction);
    }

    // Logic Trả nợ
    private void handleRepayment(Debt debt, BigDecimal amount) {
        // Check: Không được trả quá số tiền còn nợ
        // compareTo trả về 1 nếu lớn hơn, 0 nếu bằng, -1 nếu nhỏ hơn
        if (amount.compareTo(debt.getRemainingAmount()) > 0) {
            throw new IllegalArgumentException("Số tiền trả vượt quá số dư nợ hiện tại (" + debt.getRemainingAmount() + ")");
        }

        // Trừ tiền: remaining = remaining - amount
        BigDecimal newRemaining = debt.getRemainingAmount().subtract(amount);
        debt.setRemainingAmount(newRemaining);

        // Cập nhật trạng thái
        if (newRemaining.compareTo(BigDecimal.ZERO) == 0) {
            debt.setStatus(DebtStatus.PAID);
        } else {
            debt.setStatus(DebtStatus.PARTIAL);
        }
    }

    // Logic Vay thêm (Ghi thêm nợ vào khoản cũ)
    private void handleIncrease(Debt debt, BigDecimal amount) {
        // Cộng tiền: remaining = remaining + amount
        BigDecimal newRemaining = debt.getRemainingAmount().add(amount);
        debt.setRemainingAmount(newRemaining);

        // Cộng cả vào gốc (Tùy nghiệp vụ, ở đây mình cho phép tăng gốc)
        debt.setAmount(debt.getAmount().add(amount));

        // Nếu đang PAID mà vay thêm -> Quay lại PARTIAL hoặc UNPAID
        if (debt.getStatus() == DebtStatus.PAID) {
            debt.setStatus(DebtStatus.PARTIAL);
        }
    }

    @Override
    public List<TransactionResponse> getTransactionsByDebtId(Long debtId) {
        // Kiểm tra debt có tồn tại và thuộc về user không trước khi lấy list
        Debt debt = debtRepository.findById(debtId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));

        if (!debt.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Access Denied");
        }

        return transactionRepository.findByDebtIdOrderByTransactionDateDesc(debtId)
                .stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }
}