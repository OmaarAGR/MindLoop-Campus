package com.mindloop.campus.entity;

import com.mindloop.campus.enums.AcademicStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(length = 120)
    private String program;

    private Integer semester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AcademicStatus academicStatus = AcademicStatus.ACTIVO;

    public Student() {
    }

    public Student(AppUser user, String program, Integer semester) {
        this.user = user;
        this.program = program;
        this.semester = semester;
        this.academicStatus = AcademicStatus.ACTIVO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public AcademicStatus getAcademicStatus() {
        return academicStatus;
    }

    public void setAcademicStatus(AcademicStatus academicStatus) {
        this.academicStatus = academicStatus;
    }
}
