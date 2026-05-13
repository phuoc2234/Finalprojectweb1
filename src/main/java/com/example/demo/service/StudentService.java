package com.example.demo.service;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Student;
import com.example.demo.model.StudentRegistration;
import com.example.demo.repository.StudentComponentGradeRepository;
import com.example.demo.repository.StudentRegistrationRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.StudentSummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private static final String CLASS_PREFIX = "CNTT";
    private static final int MAX_STUDENTS_PER_CLASS = 10;
    private static final Pattern CLASS_PATTERN = Pattern.compile("^CNTT(\\d+)$");

    private final StudentRepository repo;
    private final StudentRegistrationRepository registrationRepository;
    private final StudentComponentGradeRepository componentGradeRepository;
    private final StudentSummaryRepository summaryRepository;

    public StudentService(StudentRepository repo,
                          StudentRegistrationRepository registrationRepository,
                          StudentComponentGradeRepository componentGradeRepository,
                          StudentSummaryRepository summaryRepository) {
        this.repo = repo;
        this.registrationRepository = registrationRepository;
        this.componentGradeRepository = componentGradeRepository;
        this.summaryRepository = summaryRepository;
    }

    public List<Student> getAll() {
        return repo.findAll();
    }

    public Student getById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay sinh vien"));
    }

    public Student create(Student student) {
        validateEmailForCreate(student.getEmail());
        if (isBlank(student.getClassName())) {
            student.setClassName(suggestNextClassName());
        }
        return repo.save(student);
    }

    public Student update(UUID id, Student student) {
        validateEmailForUpdate(student.getEmail(), id);
        Student old = getById(id);
        old.setName(student.getName());
        old.setEmail(student.getEmail());
        old.setClassName(isBlank(student.getClassName()) ? old.getClassName() : student.getClassName());
        return repo.save(old);
    }

    @Transactional
    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Khong tim thay sinh vien");
        }

        List<StudentRegistration> registrations = registrationRepository.findByStudentId(id);
        if (!registrations.isEmpty()) {
            List<UUID> registrationIds = registrations.stream()
                    .map(StudentRegistration::getId)
                    .collect(Collectors.toList());

            componentGradeRepository.deleteByRegistrationIdIn(registrationIds);
            summaryRepository.deleteByRegistrationIdIn(registrationIds);
            registrationRepository.deleteByStudentId(id);
        }

        repo.deleteById(id);
    }

    public List<Student> search(String name) {
        String keyword = name == null ? "" : name;
        return repo.findByNameContainingIgnoreCaseOrClassNameContainingIgnoreCase(keyword, keyword);
    }

    public String suggestNextClassName() {
        Map<String, Long> classCounts = repo.findAll().stream()
                .map(Student::getClassName)
                .filter(className -> !isBlank(className))
                .map(String::trim)
                .collect(Collectors.groupingBy(className -> className, Collectors.counting()));

        if (classCounts.isEmpty()) {
            return formatClassName(1);
        }

        List<Integer> orderedClassNumbers = classCounts.keySet().stream()
                .map(this::extractClassNumber)
                .filter(number -> number > 0)
                .sorted()
                .toList();

        for (Integer classNumber : orderedClassNumbers) {
            String className = formatClassName(classNumber);
            if (classCounts.getOrDefault(className, 0L) < MAX_STUDENTS_PER_CLASS) {
                return className;
            }
        }

        int nextClassNumber = orderedClassNumbers.stream()
                .max(Comparator.naturalOrder())
                .orElse(0) + 1;
        return formatClassName(nextClassNumber);
    }

    private void validateEmailForCreate(String email) {
        if (!isBlank(email) && repo.existsByEmailIgnoreCase(email.trim())) {
            throw new BadRequestException("Email sinh vien da ton tai");
        }
    }

    private void validateEmailForUpdate(String email, UUID id) {
        if (!isBlank(email) && repo.existsByEmailIgnoreCaseAndIdNot(email.trim(), id)) {
            throw new BadRequestException("Email sinh vien da ton tai");
        }
    }

    private int extractClassNumber(String className) {
        Matcher matcher = CLASS_PATTERN.matcher(className.trim().toUpperCase());
        if (!matcher.matches()) {
            return -1;
        }
        return Integer.parseInt(matcher.group(1));
    }

    private String formatClassName(int classNumber) {
        return CLASS_PREFIX + String.format("%02d", classNumber);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
