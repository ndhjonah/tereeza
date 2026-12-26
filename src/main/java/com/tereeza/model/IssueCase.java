package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "issue_case", indexes = {
        @Index(name = "idx_case_agency_page", columnList = "agency_id, id"),
        @Index(name = "idx_case_agency_status_page", columnList = "agency_id, status, id"),
        @Index(name = "idx_case_assignee_page", columnList = "agency_id, assignee_id, id"),
        @Index(name = "idx_case_open_match", columnList = "problem_type_id, latitude, longitude")
})
@DynamicUpdate
public class IssueCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_type_id")
    private ProblemType problemType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "district_id")
    private District district;

    @Column(name = "agency_id")
    private Long agencyId;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CaseStatus status;

    @Column(name = "report_count", nullable = false)
    private int reportCount;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "first_response_at")
    private Instant firstResponseAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    public IssueCase() {
    }

    public Long getId() {
        return id;
    }

    public ProblemType getProblemType() {
        return problemType;
    }

    public District getDistrict() {
        return district;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public int getReportCount() {
        return reportCount;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public Instant getFirstResponseAt() {
        return firstResponseAt;
    }

    public void setProblemType(ProblemType problemType) {
        this.problemType = problemType;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
    }

    public void setReportCount(int reportCount) {
        this.reportCount = reportCount;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public void setFirstResponseAt(Instant firstResponseAt) {
        this.firstResponseAt = firstResponseAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
