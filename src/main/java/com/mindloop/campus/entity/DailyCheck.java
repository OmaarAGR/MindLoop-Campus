package com.mindloop.campus.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "daily_checks")
public class DailyCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private Integer moodScore;

    @Column(nullable = false)
    private Integer stressLevel;

    @Column(nullable = false)
    private Integer sleepQuality;

    @Column(nullable = false)
    private Integer energyLevel;

    @Column(nullable = false)
    private Integer isolationLevel;

    @Column(nullable = false)
    private Integer academicPressure;

    @Column(columnDefinition = "TEXT")
    private String freeText;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(
            name = "daily_check_risk_factors",
            joinColumns = @JoinColumn(name = "daily_check_id"),
            inverseJoinColumns = @JoinColumn(name = "risk_factor_id")
    )
    private Set<RiskFactor> riskFactors = new HashSet<>();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Integer getMoodScore() {
        return moodScore;
    }

    public void setMoodScore(Integer moodScore) {
        this.moodScore = moodScore;
    }

    public Integer getStressLevel() {
        return stressLevel;
    }

    public void setStressLevel(Integer stressLevel) {
        this.stressLevel = stressLevel;
    }

    public Integer getSleepQuality() {
        return sleepQuality;
    }

    public void setSleepQuality(Integer sleepQuality) {
        this.sleepQuality = sleepQuality;
    }

    public Integer getEnergyLevel() {
        return energyLevel;
    }

    public void setEnergyLevel(Integer energyLevel) {
        this.energyLevel = energyLevel;
    }

    public Integer getIsolationLevel() {
        return isolationLevel;
    }

    public void setIsolationLevel(Integer isolationLevel) {
        this.isolationLevel = isolationLevel;
    }

    public Integer getAcademicPressure() {
        return academicPressure;
    }

    public void setAcademicPressure(Integer academicPressure) {
        this.academicPressure = academicPressure;
    }

    public String getFreeText() {
        return freeText;
    }

    public void setFreeText(String freeText) {
        this.freeText = freeText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<RiskFactor> getRiskFactors() {
        return riskFactors;
    }

    public void setRiskFactors(Set<RiskFactor> riskFactors) {
        this.riskFactors = riskFactors;
    }
}
