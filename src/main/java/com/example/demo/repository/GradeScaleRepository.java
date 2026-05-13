package com.example.demo.repository;

import com.example.demo.model.GradeScale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GradeScaleRepository extends JpaRepository<GradeScale, UUID> {
    List<GradeScale> findByIsActiveTrueOrderByMinScoreDesc();
}
