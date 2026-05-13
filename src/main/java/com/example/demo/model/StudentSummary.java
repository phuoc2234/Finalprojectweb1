package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "student_summaries")
public class StudentSummary {
    @Id
    @Column(name = "id", columnDefinition = "uniqueidentifier")
    private UUID id;

    @Column(name = "registration_id", columnDefinition = "uniqueidentifier")
    private UUID registrationId;

    @Column(name = "total_score")
    private BigDecimal totalScore;

    @Column(name = "scale_id", columnDefinition = "uniqueidentifier")
    private UUID scaleId;

    @Column(name = "letter_grade")
    private String letterGrade;

    @Column(name = "gpa_value")
    private BigDecimal gpaValue;

    @Column(name = "result")
    private String result;

    @Column(name = "is_active")
    private Boolean isActive;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getRegistrationId() { return registrationId; }
    public void setRegistrationId(UUID registrationId) { this.registrationId = registrationId; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public UUID getScaleId() { return scaleId; }
    public void setScaleId(UUID scaleId) { this.scaleId = scaleId; }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }

    public BigDecimal getGpaValue() { return gpaValue; }
    public void setGpaValue(BigDecimal gpaValue) { this.gpaValue = gpaValue; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
