package com.mindloop.campus.service;

import com.mindloop.campus.dto.StudentResponse;
import com.mindloop.campus.dto.UpdateStudentRequest;
import com.mindloop.campus.entity.Student;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    @Transactional
    public StudentResponse update(Long id, UpdateStudentRequest request) {
        Student student = getStudent(id);

        if (request.fullName() != null && !request.fullName().isBlank()) {
            student.getUser().setFullName(request.fullName());
        }
        if (request.program() != null) {
            student.setProgram(request.program());
        }
        if (request.semester() != null) {
            student.setSemester(request.semester());
        }
        if (request.academicStatus() != null) {
            student.setAcademicStatus(request.academicStatus());
        }

        return toResponse(student);
    }

    @Transactional
    public void deactivate(Long id) {
        Student student = getStudent(id);
        student.getUser().setActive(false);
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con id: " + id));
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getId(),
                student.getUser().getFullName(),
                student.getUser().getEmail(),
                student.getProgram(),
                student.getSemester(),
                student.getAcademicStatus().name(),
                student.getUser().isActive()
        );
    }
}
