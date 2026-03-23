package com.project.debtmanagementbackend.service;


import com.project.debtmanagementbackend.dto.request.CategoryRequest;
import com.project.debtmanagementbackend.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    List<CategoryResponse> getAllMyCategories();
    CategoryResponse getCategoryById(Long id);
    CategoryResponse updateCategory(Long id, CategoryRequest request);
    void deleteCategory(Long id);
}