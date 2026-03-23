package com.project.debtmanagementbackend.service;

import com.project.debtmanagementbackend.dto.request.ContactRequest;
import com.project.debtmanagementbackend.dto.response.ContactResponse;

import java.util.List;

public interface ContactService {
    ContactResponse createContact(ContactRequest request);
    List<ContactResponse> getAllMyContacts();
    ContactResponse getContactById(Long id);
    ContactResponse updateContact(Long id, ContactRequest request);
    void deleteContact(Long id);
}
