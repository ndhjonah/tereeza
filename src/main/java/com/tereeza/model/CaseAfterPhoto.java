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
@Table(name = "case_after_photo", indexes = @Index(name = "idx_after_photo_case", columnList = "case_id, id"))
public class CaseAfterPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_id", nullable = false, updatable = false)
    private Long caseId;

    @Column(name = "uploaded_by", nullable = false, updatable = false)
    private Long uploadedBy;

    @Column(name = "storage_key", nullable = false, updatable = false, unique = true, length = 80)
    private String storageKey;

    @Column(name = "content_type", nullable = false, updatable = false, length = 30)
    private String contentType;

    @Column(name = "size_bytes", nullable = false, updatable = false)
    private int sizeBytes;

    @Column(nullable = false, updatable = false)
    private double latitude;

    @Column(nullable = false, updatable = false)
    private double longitude;

    @Column(name = "distance_metres", nullable = false, updatable = false)
    private double distanceMetres;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CaseAfterPhoto() {
    }

    public static CaseAfterPhoto of(long caseId, long uploadedBy, String storageKey, String contentType,
                                    int sizeBytes, double latitude, double longitude, double distanceMetres,
                                    Instant now) {
        CaseAfterPhoto photo = new CaseAfterPhoto();
        photo.caseId = caseId;
        photo.uploadedBy = uploadedBy;
        photo.storageKey = storageKey;
        photo.contentType = contentType;
        photo.sizeBytes = sizeBytes;
        photo.latitude = latitude;
        photo.longitude = longitude;
        photo.distanceMetres = distanceMetres;
        photo.createdAt = now;
        return photo;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getContentType() {
        return contentType;
    }
}
