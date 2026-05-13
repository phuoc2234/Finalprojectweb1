package com.example.demo.dto;

import java.util.List;
import java.util.UUID;

public class BatchGradeEntryRequest {
    private UUID studentId;
    private UUID subjectId;
    private String note;
    private List<BatchGradeComponentRequest> components;

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public UUID getSubjectId() { return subjectId; }
    public void setSubjectId(UUID subjectId) { this.subjectId = subjectId; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<BatchGradeComponentRequest> getComponents() { return components; }
    public void setComponents(List<BatchGradeComponentRequest> components) { this.components = components; }
}
