package com.example.demo.controller;

import com.example.demo.dto.ComponentGradeResponse;
import com.example.demo.dto.BatchGradeEntryRequest;
import com.example.demo.dto.GradeEntryRequest;
import com.example.demo.dto.GradeSummaryResponse;
import com.example.demo.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/grades")
@CrossOrigin
public class GradeController {
    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping("/enter")
    public ResponseEntity<GradeSummaryResponse> enterScore(@Valid @RequestBody GradeEntryRequest request) {
        return ResponseEntity.ok(gradeService.addOrUpdateScore(request));
    }

    @PostMapping("/enter-batch")
    public ResponseEntity<GradeSummaryResponse> enterBatchScore(@RequestBody BatchGradeEntryRequest request) {
        return ResponseEntity.ok(gradeService.addOrUpdateScores(request));
    }

    @DeleteMapping("/component-score")
    public ResponseEntity<Void> deleteScore(@RequestParam UUID studentId,
                                            @RequestParam UUID subjectId,
                                            @RequestParam UUID componentId) {
        gradeService.deleteScore(studentId, subjectId, componentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<GradeSummaryResponse> getSummary(@RequestParam UUID studentId,
                                                           @RequestParam UUID subjectId) {
        return ResponseEntity.ok(gradeService.getSummary(studentId, subjectId));
    }

    @GetMapping("/component-grades")
    public List<ComponentGradeResponse> getComponentGrades() {
        return gradeService.getAllComponentGrades();
    }

    @GetMapping("/summaries")
    public List<GradeSummaryResponse> getSummaries() {
        return gradeService.getAllSummaries();
    }
}
