package com.project.debtmanagementbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank(message = "Tên hạng mục không được để trống")
    private String name;
    private String description;
}