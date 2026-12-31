package com.tereeza.service;

import com.tereeza.dto.response.ReportNote;
import com.tereeza.storage.StoredPhoto;
import com.tereeza.repository.ReportPhotoRepository;
import com.tereeza.repository.ReportRepository;
import com.tereeza.storage.FileStore;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaseEvidence {

    private final ReportRepository reports;
    private final ReportPhotoRepository photos;
    private final FileStore fileStore;

    CaseEvidence(ReportRepository reports, ReportPhotoRepository photos, FileStore fileStore) {
        this.reports = reports;
        this.photos = photos;
        this.fileStore = fileStore;
    }

    @Transactional(readOnly = true)
    public List<ReportNote> reports(long caseId) {
        return reports.findByIssueCaseIdOrderById(caseId).stream()
                .map(r -> new ReportNote(r.getLandmark(), r.getNote(), r.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> beforePhotoIds(long caseId) {
        return photos.idsForCase(caseId);
    }

    @Transactional(readOnly = true)
    public Optional<StoredPhoto> beforePhoto(long caseId, long photoId) {
        return photos.findForCase(caseId, photoId)
                .map(p -> new StoredPhoto(fileStore.read(p.getStorageKey()), p.getContentType()));
    }
}
