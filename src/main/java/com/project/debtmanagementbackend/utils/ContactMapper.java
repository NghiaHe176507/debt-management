package com.project.debtmanagementbackend.utils;

import com.project.debtmanagementbackend.dto.response.ContactResponse;
import com.project.debtmanagementbackend.entity.Contact;
import org.springframework.stereotype.Component;

@Component
public class ContactMapper {
    public ContactResponse toResponse(Contact contact) {
        if (contact == null) return null;
        return ContactResponse.builder()
                .id(contact.getId())
                .name(contact.getName())
                .phone(contact.getPhone())
                .email(contact.getEmail())
                .address(contact.getAddress())
                .build();
    }
}