package com.example.demo.controller;

import com.example.demo.model.GradeComponent;
import com.example.demo.model.GradeScale;
import com.example.demo.model.StudentComponentGrade;
import com.example.demo.model.StudentSummary;
import com.example.demo.repository.GradeComponentRepository;
import com.example.demo.repository.GradeScaleRepository;
import com.example.demo.repository.StudentComponentGradeRepository;
import com.example.demo.repository.StudentSummaryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/grade-data")
public class GradeDataController {
    private final GradeComponentRepository gradeComponentRepository;
    private final StudentComponentGradeRepository studentComponentGradeRepository;
    private final StudentSummaryRepository studentSummaryRepository;
    private final GradeScaleRepository gradeScaleRepository;

    public GradeDataController(
            GradeComponentRepository gradeComponentRepository,
            StudentComponentGradeRepository studentComponentGradeRepository,
            StudentSummaryRepository studentSummaryRepository,
            GradeScaleRepository gradeScaleRepository
    ) {
        this.gradeComponentRepository = gradeComponentRepository;
        this.studentComponentGradeRepository = studentComponentGradeRepository;
        this.studentSummaryRepository = studentSummaryRepository;
        this.gradeScaleRepository = gradeScaleRepository;
    }

    @GetMapping("/components")
    public List<GradeComponent> getComponents() {
        return gradeComponentRepository.findAll();
    }

    @GetMapping("/component-grades")
    public List<StudentComponentGrade> getComponentGrades() {
        return studentComponentGradeRepository.findAll();
    }

    @GetMapping("/summaries")
    public List<StudentSummary> getSummaries() {
        return studentSummaryRepository.findAll();
    }

    @GetMapping("/scales")
    public List<GradeScale> getScales() {
        return gradeScaleRepository.findAll();
    }
}
