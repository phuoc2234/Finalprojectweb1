package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class GradeEntryRequest {
    @NotNull(message = "StudentId bat buoc")
    private UUID studentId;

    @NotNull(message = "SubjectId bat buoc")
    private UUID subjectId;

    @NotNull(message = "ComponentId bat buoc")
    private UUID componentId;

    @NotNull(message = "Diem bat buoc")
    @DecimalMin(value = "0.0", message = "Diem tu 0 den 10")
    @DecimalMax(value = "10.0", message = "Diem tu 0 den 10")
    private BigDecimal score;

    private String note;

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public UUID getSubjectId() { return subjectId; }
    public void setSubjectId(UUID subjectId) { this.subjectId = subjectId; }

    public UUID getComponentId() { return componentId; }
    public void setComponentId(UUID componentId) { this.componentId = componentId; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
