package com.example.demo.repository;

import com.example.demo.model.StudentSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentSummaryRepository extends JpaRepository<StudentSummary, UUID> {
    Optional<StudentSummary> findByRegistrationId(UUID registrationId);
    void deleteByRegistrationIdIn(List<UUID> registrationIds);
}
