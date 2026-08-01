package com.guardians.domain.job.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@Entity
@Table(name = "jobs", uniqueConstraints = @UniqueConstraint(name = "uk_jobs_external_id", columnNames = "external_id"))
@Getter
@NoArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false)
    private String location;

    @Column(name = "employment_type", nullable = false)
    private String employmentType;

    @Column(name = "career_level", nullable = false)
    private String careerLevel;

    private String salary;

    private LocalDate deadline;

    private String sourceUrl;

    // 워크넷 구인인증번호 등 외부 소스의 고유 식별자. 관리자가 수동으로 등록한 공고는 null.
    // unique 제약은 여러 행이 null인 것은 허용하므로 수동 등록 공고끼리는 충돌하지 않는다.
    @Column(name = "external_id")
    private String externalId;

    private Boolean isActive;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        if (this.isActive == null) this.isActive = true;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description, String salary, LocalDate deadline, Boolean isActive) {
        this.title = title;
        this.description = description;
        this.salary = salary;
        this.deadline = deadline;
        this.isActive = isActive;
    }
}