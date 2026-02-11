package com.project.debtmanagementbackend.repository;


import com.project.debtmanagementbackend.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByUserId(Long userId);

    List<Contact> findByUserIdAndNameContainingIgnoreCase(Long userId, String name);
}
