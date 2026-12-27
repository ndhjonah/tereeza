package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "report_photo", indexes = @Index(name = "idx_photo_report", columnList = "report_id"))
public class ReportPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false, updatable = false)
    private Long reportId;

    @Column(name = "storage_key", nullable = false, updatable = false, unique = true, length = 80)
    private String storageKey;

    @Column(name = "content_type", nullable = false, updatable = false, length = 30)
    private String contentType;

    @Column(name = "size_bytes", nullable = false, updatable = false)
    private int sizeBytes;

    @Column(nullable = false, updatable = false, length = 10)
    private String kind;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ReportPhoto() {
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getContentType() {
        return contentType;
    }

    public static ReportPhoto before(long reportId, String storageKey, ImageType type, int sizeBytes, Instant now) {
        ReportPhoto photo = new ReportPhoto();
        photo.reportId = reportId;
        photo.storageKey = storageKey;
        photo.contentType = type.contentType();
        photo.sizeBytes = sizeBytes;
        photo.kind = "BEFORE";
        photo.createdAt = now;
        return photo;
    }
}