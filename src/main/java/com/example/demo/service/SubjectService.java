package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Subject;
import com.example.demo.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SubjectService {
    private final SubjectRepository repo;

    public SubjectService(SubjectRepository repo) {
        this.repo = repo;
    }

    public List<Subject> getAll() {
        return repo.findAll();
    }

    public Subject getById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay mon hoc"));
    }

    public Subject create(Subject subject) {
        return repo.save(subject);
    }

    public Subject update(UUID id, Subject subject) {
        Subject old = getById(id);
        old.setCode(subject.getCode());
        old.setName(subject.getName());
        old.setCredit(subject.getCredit());
        old.setIsActive(subject.getIsActive());
        return repo.save(old);
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Khong tim thay mon hoc");
        }
        repo.deleteById(id);
    }
}
