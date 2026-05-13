package com.example.demo.repository;

import com.example.demo.model.StudentComponentGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentComponentGradeRepository extends JpaRepository<StudentComponentGrade, UUID> {
    List<StudentComponentGrade> findByRegistrationId(UUID registrationId);
    Optional<StudentComponentGrade> findByRegistrationIdAndComponentId(UUID registrationId, UUID componentId);
    void deleteByRegistrationIdIn(List<UUID> registrationIds);
}
