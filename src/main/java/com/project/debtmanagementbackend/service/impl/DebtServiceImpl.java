package com.project.debtmanagementbackend.service.impl;


import com.project.debtmanagementbackend.dto.request.DebtRequest;
import com.project.debtmanagementbackend.dto.response.DebtResponse;
import com.project.debtmanagementbackend.entity.Category;
import com.project.debtmanagementbackend.entity.Contact;
import com.project.debtmanagementbackend.entity.Debt;
import com.project.debtmanagementbackend.entity.User;
import com.project.debtmanagementbackend.entity.enums.DebtStatus;
import com.project.debtmanagementbackend.entity.enums.DebtType;
import com.project.debtmanagementbackend.exception.ResourceNotFoundException;
import com.project.debtmanagementbackend.repository.CategoryRepository;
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
@RequiredArgsConstructor
public class DebtServiceImpl implements DebtService {

    private final DebtRepository debtRepository;
    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository; // Thêm repo này
    private final DebtMapper debtMapper;

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @Override
    @Transactional
    public DebtResponse createDebt(DebtRequest request) {
        Long currentUserId = getCurrentUserId();

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (!contact.getUser().getId().equals(currentUserId)) {
            throw new ResourceNotFoundException("Contact does not belong to this user");
        }

        // Xử lý Category (Nếu người dùng có truyền lên)
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            if (!category.getUser().getId().equals(currentUserId)) {
                throw new ResourceNotFoundException("Category does not belong to this user");
            }
        }

        Debt debt = Debt.builder()
                .user(user)
                .contact(contact)
                .category(category) // Gán category vào đây
                .amount(request.getAmount())
                .remainingAmount(request.getAmount())
                .type(request.getType())
                .status(DebtStatus.UNPAID)
                .startDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now())
                .dueDate(request.getDueDate())
                .note(request.getNote())
                .build();

        Debt savedDebt = debtRepository.save(debt);
        return debtMapper.toResponse(savedDebt);
    }

    @Override
    public List<DebtResponse> getAllDebts(DebtType type, DebtStatus status) {
        return List.of();
    }


    @Override
    public List<DebtResponse> getAllDebts(DebtType type, DebtStatus status, Long contactId, Long categoryId, Integer month, Integer year) {
        List<Debt> debts = debtRepository.findWithAdvancedFilters(
                getCurrentUserId(), type, status, contactId, categoryId, month, year
        );

        return debts.stream()
                .map(debtMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DebtResponse getDebtById(Long id) {
        Debt debt = debtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));

        if (!debt.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Debt not found (Access Denied)");
        }

        return debtMapper.toResponse(debt);
    }
}