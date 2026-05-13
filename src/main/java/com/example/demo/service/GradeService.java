package com.example.demo.service;

import com.example.demo.dto.ComponentGradeResponse;
import com.example.demo.dto.BatchGradeComponentRequest;
import com.example.demo.dto.BatchGradeEntryRequest;
import com.example.demo.dto.GradeEntryRequest;
import com.example.demo.dto.GradeSummaryResponse;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.GradeComponent;
import com.example.demo.model.GradeScale;
import com.example.demo.model.Student;
import com.example.demo.model.StudentComponentGrade;
import com.example.demo.model.StudentRegistration;
import com.example.demo.model.StudentSummary;
import com.example.demo.model.Subject;
import com.example.demo.repository.GradeComponentRepository;
import com.example.demo.repository.GradeScaleRepository;
import com.example.demo.repository.StudentComponentGradeRepository;
import com.example.demo.repository.StudentRegistrationRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.StudentSummaryRepository;
import com.example.demo.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GradeService {
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final GradeComponentRepository gradeComponentRepository;
    private final StudentRegistrationRepository registrationRepository;
    private final StudentComponentGradeRepository componentGradeRepository;
    private final StudentSummaryRepository summaryRepository;
    private final GradeScaleRepository gradeScaleRepository;

    public GradeService(
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            GradeComponentRepository gradeComponentRepository,
            StudentRegistrationRepository registrationRepository,
            StudentComponentGradeRepository componentGradeRepository,
            StudentSummaryRepository summaryRepository,
            GradeScaleRepository gradeScaleRepository
    ) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.gradeComponentRepository = gradeComponentRepository;
        this.registrationRepository = registrationRepository;
        this.componentGradeRepository = componentGradeRepository;
        this.summaryRepository = summaryRepository;
        this.gradeScaleRepository = gradeScaleRepository;
    }

    public GradeSummaryResponse addOrUpdateScore(GradeEntryRequest request) {
        validateScore(request.getScore());
        Student student = findStudent(request.getStudentId());
        Subject subject = findSubject(request.getSubjectId());
        StudentRegistration registration = getOrCreateRegistration(student.getId(), subject.getId());
        upsertScore(registration.getId(), request.getComponentId(), request.getScore(), request.getNote());

        StudentSummary summary = recomputeSummary(registration.getId());
        return toSummaryResponse(summary, registration, student, subject);
    }

    @Transactional
    public GradeSummaryResponse addOrUpdateScores(BatchGradeEntryRequest request) {
        if (request.getStudentId() == null || request.getSubjectId() == null) {
            throw new BadRequestException("StudentId va SubjectId bat buoc");
        }
        if (request.getComponents() == null || request.getComponents().isEmpty()) {
            throw new BadRequestException("Danh sach diem bat buoc");
        }

        Student student = findStudent(request.getStudentId());
        Subject subject = findSubject(request.getSubjectId());
        StudentRegistration registration = getOrCreateRegistration(student.getId(), subject.getId());

        for (BatchGradeComponentRequest componentRequest : request.getComponents()) {
            if (componentRequest.getComponentId() == null) {
                throw new BadRequestException("ComponentId bat buoc");
            }
            if (componentRequest.getScore() == null) {
                deleteExistingScore(registration.getId(), componentRequest.getComponentId());
                continue;
            }
            validateScore(componentRequest.getScore());
            upsertScore(registration.getId(), componentRequest.getComponentId(), componentRequest.getScore(), request.getNote());
        }

        List<StudentComponentGrade> remainingGrades = componentGradeRepository.findByRegistrationId(registration.getId());
        if (remainingGrades.isEmpty()) {
            summaryRepository.findByRegistrationId(registration.getId()).ifPresent(summaryRepository::delete);
            GradeSummaryResponse response = new GradeSummaryResponse();
            response.setRegistrationId(registration.getId());
            response.setStudentId(student.getId());
            response.setStudentName(student.getName());
            response.setClassName(student.getClassName());
            response.setSubjectId(subject.getId());
            response.setSubjectName(subject.getName());
            response.setResult("Chua co tong ket");
            return response;
        }

        StudentSummary summary = recomputeSummary(registration.getId());
        return toSummaryResponse(summary, registration, student, subject);
    }

    public void deleteScore(UUID studentId, UUID subjectId, UUID componentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay sinh vien"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay mon hoc"));
        GradeComponent component = gradeComponentRepository.findById(componentId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay thanh phan diem"));

        StudentRegistration registration = registrationRepository
                .findByStudentIdAndSubjectId(student.getId(), subject.getId())
                .orElseThrow(() -> new NotFoundException("Chua co dang ky mon hoc"));

        StudentComponentGrade componentGrade = componentGradeRepository
                .findByRegistrationIdAndComponentId(registration.getId(), component.getId())
                .orElseThrow(() -> new NotFoundException("Khong tim thay diem thanh phan de xoa"));

        componentGradeRepository.delete(componentGrade);

        if (componentGradeRepository.findByRegistrationId(registration.getId()).isEmpty()) {
            summaryRepository.findByRegistrationId(registration.getId())
                    .ifPresent(summaryRepository::delete);
            return;
        }

        recomputeSummary(registration.getId());
    }

    public GradeSummaryResponse getSummary(UUID studentId, UUID subjectId) {
        StudentRegistration registration = registrationRepository
                .findByStudentIdAndSubjectId(studentId, subjectId)
                .orElseThrow(() -> new NotFoundException("Chua co dang ky mon hoc"));
        StudentSummary summary = summaryRepository.findByRegistrationId(registration.getId())
                .orElseThrow(() -> new NotFoundException("Chua co tong ket"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay sinh vien"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay mon hoc"));
        return toSummaryResponse(summary, registration, student, subject);
    }

    public List<ComponentGradeResponse> getAllComponentGrades() {
        List<StudentComponentGrade> grades = componentGradeRepository.findAll();
        if (grades.isEmpty()) {
            return List.of();
        }

        Map<UUID, StudentRegistration> registrations = registrationRepository.findAll().stream()
                .collect(Collectors.toMap(StudentRegistration::getId, Function.identity()));
        Map<UUID, Student> students = studentRepository.findAll().stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        Map<UUID, Subject> subjects = subjectRepository.findAll().stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
        Map<UUID, GradeComponent> components = gradeComponentRepository.findAll().stream()
                .collect(Collectors.toMap(GradeComponent::getId, Function.identity()));

        List<ComponentGradeResponse> responses = new ArrayList<>();
        for (StudentComponentGrade grade : grades) {
            StudentRegistration reg = registrations.get(grade.getRegistrationId());
            if (reg == null) {
                continue;
            }
            Student student = students.get(reg.getStudentId());
            Subject subject = subjects.get(reg.getSubjectId());
            GradeComponent component = components.get(grade.getComponentId());
            responses.add(toComponentResponse(grade, reg, student, subject, component));
        }
        return responses;
    }

    public List<GradeSummaryResponse> getAllSummaries() {
        List<StudentSummary> summaries = summaryRepository.findAll();
        if (summaries.isEmpty()) {
            return List.of();
        }

        Map<UUID, StudentRegistration> registrations = registrationRepository.findAll().stream()
                .collect(Collectors.toMap(StudentRegistration::getId, Function.identity()));
        Map<UUID, Student> students = studentRepository.findAll().stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        Map<UUID, Subject> subjects = subjectRepository.findAll().stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));

        List<GradeSummaryResponse> responses = new ArrayList<>();
        for (StudentSummary summary : summaries) {
            StudentRegistration reg = registrations.get(summary.getRegistrationId());
            if (reg == null) {
                continue;
            }
            Student student = students.get(reg.getStudentId());
            Subject subject = subjects.get(reg.getSubjectId());
            responses.add(toSummaryResponse(summary, reg, student, subject));
        }
        return responses;
    }

    private StudentRegistration createRegistration(UUID studentId, UUID subjectId) {
        StudentRegistration registration = new StudentRegistration();
        registration.setStudentId(studentId);
        registration.setSubjectId(subjectId);
        registration.setRegisteredAt(LocalDateTime.now());
        registration.setIsActive(Boolean.TRUE);
        return registrationRepository.save(registration);
    }

    private Student findStudent(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay sinh vien"));
    }

    private Subject findSubject(UUID subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay mon hoc"));
    }

    private StudentRegistration getOrCreateRegistration(UUID studentId, UUID subjectId) {
        return registrationRepository
                .findByStudentIdAndSubjectId(studentId, subjectId)
                .orElseGet(() -> createRegistration(studentId, subjectId));
    }

    private void upsertScore(UUID registrationId, UUID componentId, BigDecimal score, String note) {
        GradeComponent component = gradeComponentRepository.findById(componentId)
                .orElseThrow(() -> new NotFoundException("Khong tim thay thanh phan diem"));

        StudentComponentGrade componentGrade = componentGradeRepository
                .findByRegistrationIdAndComponentId(registrationId, component.getId())
                .orElseGet(StudentComponentGrade::new);

        if (componentGrade.getId() == null) {
            componentGrade.setId(UUID.randomUUID());
        }
        componentGrade.setRegistrationId(registrationId);
        componentGrade.setComponentId(component.getId());
        componentGrade.setScore(score);
        componentGrade.setNote(note);
        componentGrade.setGradedAt(LocalDateTime.now());
        componentGrade.setIsActive(Boolean.TRUE);
        componentGradeRepository.save(componentGrade);
    }

    private void deleteExistingScore(UUID registrationId, UUID componentId) {
        componentGradeRepository.findByRegistrationIdAndComponentId(registrationId, componentId)
                .ifPresent(componentGradeRepository::delete);
    }

    private StudentSummary recomputeSummary(UUID registrationId) {
        List<StudentComponentGrade> grades = componentGradeRepository.findByRegistrationId(registrationId);
        if (grades.isEmpty()) {
            throw new BadRequestException("Chua co diem de tinh tong ket");
        }

        Map<UUID, GradeComponent> components = gradeComponentRepository.findAll().stream()
                .collect(Collectors.toMap(GradeComponent::getId, Function.identity()));

        BigDecimal total = BigDecimal.ZERO;
        for (StudentComponentGrade grade : grades) {
            GradeComponent component = components.get(grade.getComponentId());
            if (component == null || component.getWeightPercentage() == null) {
                continue;
            }
            BigDecimal weight = component.getWeightPercentage().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            total = total.add(grade.getScore().multiply(weight));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        GradeScale scale = matchScale(total);

        StudentSummary summary = summaryRepository.findByRegistrationId(registrationId)
                .orElseGet(StudentSummary::new);
        if (summary.getId() == null) {
            summary.setId(UUID.randomUUID());
        }
        summary.setRegistrationId(registrationId);
        summary.setTotalScore(total);
        if (scale != null) {
            summary.setScaleId(scale.getId());
            summary.setLetterGrade(scale.getLetterGrade());
            summary.setGpaValue(scale.getGpaValue());
            summary.setResult(isPass(scale.getLetterGrade()) ? "Dat" : "Khong dat");
        } else {
            summary.setScaleId(null);
            summary.setLetterGrade(null);
            summary.setGpaValue(null);
            summary.setResult("Chua xep loai");
        }
        summary.setIsActive(Boolean.TRUE);
        return summaryRepository.save(summary);
    }

    private GradeScale matchScale(BigDecimal total) {
        List<GradeScale> scales = gradeScaleRepository.findByIsActiveTrueOrderByMinScoreDesc();
        for (GradeScale scale : scales) {
            if (scale.getMinScore() == null || scale.getMaxScore() == null) {
                continue;
            }
            if (total.compareTo(scale.getMinScore()) >= 0 && total.compareTo(scale.getMaxScore()) <= 0) {
                return scale;
            }
        }
        return null;
    }

    private boolean isPass(String letter) {
        if (letter == null) {
            return false;
        }
        return !letter.equalsIgnoreCase("F");
    }

    private void validateScore(BigDecimal score) {
        if (score == null) {
            throw new BadRequestException("Diem bat buoc");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.TEN) > 0) {
            throw new BadRequestException("Diem phai tu 0 den 10");
        }
    }

    private GradeSummaryResponse toSummaryResponse(StudentSummary summary, StudentRegistration reg, Student student, Subject subject) {
        GradeSummaryResponse response = new GradeSummaryResponse();
        response.setRegistrationId(reg.getId());
        response.setStudentId(student != null ? student.getId() : null);
        response.setStudentName(student != null ? student.getName() : null);
        response.setClassName(student != null ? student.getClassName() : null);
        response.setSubjectId(subject != null ? subject.getId() : null);
        response.setSubjectName(subject != null ? subject.getName() : null);
        response.setTotalScore(summary.getTotalScore());
        response.setLetterGrade(summary.getLetterGrade());
        response.setGpaValue(summary.getGpaValue());
        response.setResult(summary.getResult());
        return response;
    }

    private ComponentGradeResponse toComponentResponse(StudentComponentGrade grade,
                                                      StudentRegistration reg,
                                                      Student student,
                                                      Subject subject,
                                                      GradeComponent component) {
        ComponentGradeResponse response = new ComponentGradeResponse();
        response.setId(grade.getId());
        response.setRegistrationId(reg.getId());
        response.setStudentId(student != null ? student.getId() : null);
        response.setStudentName(student != null ? student.getName() : null);
        response.setClassName(student != null ? student.getClassName() : null);
        response.setSubjectId(subject != null ? subject.getId() : null);
        response.setSubjectName(subject != null ? subject.getName() : null);
        response.setComponentId(component != null ? component.getId() : null);
        response.setComponentName(component != null ? component.getComponentName() : null);
        response.setWeightPercentage(component != null ? component.getWeightPercentage() : null);
        response.setScore(grade.getScore());
        response.setGradedAt(grade.getGradedAt());
        response.setNote(grade.getNote());
        return response;
    }
}
