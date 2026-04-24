package com.mindloop.campus.entity;

import com.mindloop.campus.enums.RiskLevel;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "weekly_summaries")
public class WeeklySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private LocalDate weekStart;

    @Column(nullable = false)
    private LocalDate weekEnd;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal averageStress;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal averageMood;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RiskLevel riskLevel;

    @Column(columnDefinition = "TEXT")
    private String aiAnalysis;

    @Column(columnDefinition = "TEXT")
    private String actionPlan;

    @ManyToMany
    @JoinTable(
            name = "weekly_summary_resources",
            joinColumns = @JoinColumn(name = "weekly_summary_id"),
            inverseJoinColumns = @JoinColumn(name = "support_resource_id")
    )
    private Set<SupportResource> supportResources = new HashSet<>();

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

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public LocalDate getWeekEnd() {
        return weekEnd;
    }

    public void setWeekEnd(LocalDate weekEnd) {
        this.weekEnd = weekEnd;
    }

    public BigDecimal getAverageStress() {
        return averageStress;
    }

    public void setAverageStress(BigDecimal averageStress) {
        this.averageStress = averageStress;
    }

    public BigDecimal getAverageMood() {
        return averageMood;
    }

    public void setAverageMood(BigDecimal averageMood) {
        this.averageMood = averageMood;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(String aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }

    public String getActionPlan() {
        return actionPlan;
    }

    public void setActionPlan(String actionPlan) {
        this.actionPlan = actionPlan;
    }

    public Set<SupportResource> getSupportResources() {
        return supportResources;
    }

    public void setSupportResources(Set<SupportResource> supportResources) {
        this.supportResources = supportResources;
    }
}
