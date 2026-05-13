package com.example.demo.repository;

import com.example.demo.model.StudentRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRegistrationRepository extends JpaRepository<StudentRegistration, UUID> {
    Optional<StudentRegistration> findByStudentIdAndSubjectId(UUID studentId, UUID subjectId);
    List<StudentRegistration> findByStudentId(UUID studentId);
    void deleteByStudentId(UUID studentId);
}
