package com.project.debtmanagementbackend.service.impl;


import com.project.debtmanagementbackend.dto.request.DebtRequest;
import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.Contact;
import com.project.debtmanagementbackend.entity.Debt;
import com.project.debtmanagementbackend.entity.User;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import com.project.debtmanagementbackend.exception.ResourceNotFoundException;
import com.project.debtmanagementbackend.repository.ContactRepository;
import com.project.debtmanagementbackend.repository.DebtRepository;
import com.project.debtmanagementbackend.repository.UserRepository;
import com.project.debtmanagementbackend.security.services.UserDetailsImpl;
import com.project.debtmanagementbackend.service.DebtService;
import com.project.debtmanagementbackend.utils.DebtMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // Lombok tự tạo Constructor cho các biến final (Dependency Injection)
public class DebtServiceImpl implements DebtService {

    private final DebtRepository debtRepository;
    private final ContactRepository contactRepository;
    private final UserRepository userRepository; // Dùng để lấy user giả
    private final DebtMapper debtMapper;

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @Override
    @Transactional // Đảm bảo tính toàn vẹn dữ liệu
    public DebtResponse createDebt(DebtRequest request) {
        // 1. Kiểm tra User có tồn tại không
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Kiểm tra Contact có tồn tại và thuộc về User này không
        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (!contact.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Contact does not belong to this user");
        }

        // 3. Map DTO -> Entity
        Debt debt = Debt.builder()
                .user(user)
                .contact(contact)
                .amount(request.getAmount())
                // Logic: Khi mới tạo, tiền còn lại = tổng tiền gốc
                .remainingAmount(request.getAmount())
                .type(request.getType())
                .status(DebtStatus.UNPAID)
                .startDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now())
                .dueDate(request.getDueDate())
                .note(request.getNote())
                .build();

        // 4. Lưu vào DB
        Debt savedDebt = debtRepository.save(debt);

        // 5. Trả về DTO Response
        return debtMapper.toResponse(savedDebt);
    }

    @Override
    public List<DebtResponse> getAllDebts(DebtType type, DebtStatus status) {
        // Lấy tất cả nợ của user hiện tại
        List<Debt> debts;

        // Xử lý bộ lọc đơn giản (Logic này có thể tối ưu bằng Query động sau này)
        if (type != null) {
            debts = debtRepository.findByUserIdAndType(getCurrentUserId(), type);
        } else if (status != null) {
            debts = debtRepository.findByUserIdAndStatus(getCurrentUserId(), status);
        } else {
            debts = debtRepository.findByUserId(getCurrentUserId());
        }

        // Convert List<Entity> -> List<DTO>
        return debts.stream()
                .map(debtMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DebtResponse getDebtById(Long id) {
        Debt debt = debtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));

        // Bảo mật: Không cho xem nợ của người khác
        if (!debt.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Debt not found (Access Denied)");
        }

        return debtMapper.toResponse(debt);
    }

}