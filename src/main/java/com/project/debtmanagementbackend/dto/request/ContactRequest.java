package com.project.debtmanagementbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ContactRequest {
    @NotBlank(message = "Tên danh bạ không được để trống")
    private String name;

    private String phone;
    private String email;
    private String address;
}