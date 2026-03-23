package com.project.debtmanagementbackend.service.impl;


import com.project.debtmanagementbackend.dto.request.ContactRequest;
import com.project.debtmanagementbackend.dto.response.ContactResponse;
import com.project.debtmanagementbackend.entity.Contact;
import com.project.debtmanagementbackend.entity.User;
import com.project.debtmanagementbackend.exception.ResourceNotFoundException;
import com.project.debtmanagementbackend.repository.ContactRepository;
import com.project.debtmanagementbackend.repository.UserRepository;
import com.project.debtmanagementbackend.security.services.UserDetailsImpl;
import com.project.debtmanagementbackend.service.ContactService;
import com.project.debtmanagementbackend.utils.ContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final ContactMapper contactMapper;

    private Long getCurrentUserId() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    @Override
    public ContactResponse createContact(ContactRequest request) {
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Contact contact = Contact.builder()
                .user(user)
                .name(request.getName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                // isDeleted đã mặc định là false qua @Builder.Default
                .build();

        return contactMapper.toResponse(contactRepository.save(contact));
    }

    @Override
    public List<ContactResponse> getAllMyContacts() {
        return contactRepository.findByUserId(getCurrentUserId())
                .stream().map(contactMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ContactResponse getContactById(Long id) {
        Contact contact = getContactEntity(id);
        return contactMapper.toResponse(contact);
    }

    @Override
    public ContactResponse updateContact(Long id, ContactRequest request) {
        Contact contact = getContactEntity(id);

        contact.setName(request.getName());
        contact.setPhone(request.getPhone());
        contact.setEmail(request.getEmail());
        contact.setAddress(request.getAddress());

        return contactMapper.toResponse(contactRepository.save(contact));
    }

    @Override
    public void deleteContact(Long id) {
        Contact contact = getContactEntity(id);
        // THỰC HIỆN SOFT DELETE (Thay vì contactRepository.delete(contact))
        contact.setIsDeleted(true);
        contactRepository.save(contact);
    }

    // Hàm tiện ích: Tái sử dụng việc kiểm tra Contact có tồn tại & thuộc về User hay không
    private Contact getContactEntity(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (!contact.getUser().getId().equals(getCurrentUserId())) {
            throw new ResourceNotFoundException("Access Denied");
        }
        return contact;
    }
}