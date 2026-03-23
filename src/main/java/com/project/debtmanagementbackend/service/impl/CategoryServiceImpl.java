package com.project.debtmanagementbackend.service.impl;

import com.project.debtmanagementbackend.dto.request.CategoryRequest;
import com.project.debtmanagementbackend.dto.response.CategoryResponse;
import com.project.debtmanagementbackend.entity.Category;
import com.project.debtmanagementbackend.entity.User;
import com.project.debtmanagementbackend.exception.ResourceNotFoundException;
import com.project.debtmanagementbackend.repository.CategoryRepository;
import com.project.debtmanagementbackend.repository.UserRepository;
import com.project.debtmanagementbackend.security.services.UserDetailsImpl;
import com.project.debtmanagementbackend.service.CategoryService;
import com.project.debtmanagementbackend.utils.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CategoryMapper categoryMapper;

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    public List<CategoryResponse> getAllMyCategories() {
        return categoryRepository.findByUserId(getCurrentUserId())
                .stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryResponse getCategoryById(Long id) {
        Category category = getCategoryEntity(id);
        return categoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = getCategoryEntity(id);

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(updatedCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = getCategoryEntity(id);
        categoryRepository.delete(category);
    }

    private Category getCategoryEntity(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Access Denied: This category does not belong to you");
        }
        return category;
    }
}