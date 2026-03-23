package com.project.debtmanagementbackend.utils;

import com.project.debtmanagementbackend.dto.response.CategoryResponse;
import com.project.debtmanagementbackend.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryResponse toResponse(Category category) {
        if (category == null) return null;
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}