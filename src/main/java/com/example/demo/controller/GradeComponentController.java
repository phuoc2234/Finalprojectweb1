package com.example.demo.controller;

import com.example.demo.model.GradeComponent;
import com.example.demo.service.GradeComponentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/grade-components")
@CrossOrigin
public class GradeComponentController {
    private final GradeComponentService service;

    public GradeComponentController(GradeComponentService service) {
        this.service = service;
    }

    @GetMapping
    public List<GradeComponent> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public GradeComponent getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<GradeComponent> create(@Valid @RequestBody GradeComponent component) {
        return ResponseEntity.ok(service.create(component));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradeComponent> update(@PathVariable UUID id,
                                                 @Valid @RequestBody GradeComponent component) {
        return ResponseEntity.ok(service.update(id, component));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
