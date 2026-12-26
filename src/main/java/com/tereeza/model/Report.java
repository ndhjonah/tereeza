package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "report", indexes = {
        @Index(name = "idx_report_case", columnList = "case_id"),
        @Index(name = "idx_report_reporter", columnList = "reporter_id")
})
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id")
    private IssueCase issueCase;

    @Column(name = "submission_id", nullable = false, updatable = false, unique = true)
    private UUID submissionId;

    @Column(name = "code_hash", nullable = false, updatable = false, unique = true, length = 64)
    private String codeHash;

    @Column(name = "code_attempt", nullable = false, updatable = false)
    private int codeAttempt;

    @Column(name = "reporter_id", updatable = false)
    private Long reporterId;

    @Column(length = 200)
    private String landmark;

    @Column(length = 1000)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Report() {
    }

    public static Report create(IssueCase issueCase, UUID submissionId, String codeHash, int codeAttempt,
                                Long reporterId, String landmark, String note, Instant now) {
        Report report = new Report();
        report.issueCase = issueCase;
        report.submissionId = submissionId;
        report.codeHash = codeHash;
        report.codeAttempt = codeAttempt;
        report.reporterId = reporterId;
        report.landmark = landmark;
        report.note = note;
        report.createdAt = now;
        return report;
    }

    public Long getId() {
        return id;
    }

    public IssueCase getIssueCase() {
        return issueCase;
    }

    public UUID getSubmissionId() {
        return submissionId;
    }

    public int getCodeAttempt() {
        return codeAttempt;
    }

    public String getLandmark() {
        return landmark;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}