package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.GradeComponent;
import com.example.demo.repository.GradeComponentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GradeComponentService {
    private final GradeComponentRepository repo;

    public GradeComponentService(GradeComponentRepository repo) {
        this.repo = repo;
    }

    public List<GradeComponent> getAll() {
        return repo.findAll();
    }

    public GradeComponent getById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay thanh phan diem"));
    }

    public GradeComponent create(GradeComponent component) {
        if (component.getId() == null) {
            component.setId(UUID.randomUUID());
        }
        return repo.save(component);
    }

    public GradeComponent update(UUID id, GradeComponent component) {
        GradeComponent old = getById(id);
        old.setComponentCode(component.getComponentCode());
        old.setComponentName(component.getComponentName());
        old.setWeightPercentage(component.getWeightPercentage());
        old.setIsActive(component.getIsActive());
        return repo.save(old);
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Khong tim thay thanh phan diem");
        }
        repo.deleteById(id);
    }
}
