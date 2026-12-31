package com.tereeza.service;

import com.tereeza.dto.response.CasePage;
import com.tereeza.dto.response.CaseSummary;
import com.tereeza.storage.StoredPhoto;
import com.tereeza.exception.NotFoundException;
import com.tereeza.model.CaseAfterPhoto;
import com.tereeza.model.CaseStatus;
import com.tereeza.model.IssueCase;
import com.tereeza.model.Role;
import com.tereeza.repository.CaseAfterPhotoRepository;
import com.tereeza.repository.IssueCaseRepository;
import com.tereeza.auth.CurrentUser;
import com.tereeza.storage.FileStore;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffCaseService {

    private static final int MAX_PAGE_SIZE = 100;

    private final IssueCaseRepository cases;
    private final CaseAccess access;
    private final CaseEvidence evidence;
    private final CaseAfterPhotoRepository afterPhotos;
    private final FileStore fileStore;

    StaffCaseService(IssueCaseRepository cases, CaseAccess access, CaseEvidence evidence,
                     CaseAfterPhotoRepository afterPhotos, FileStore fileStore) {
        this.cases = cases;
        this.access = access;
        this.evidence = evidence;
        this.afterPhotos = afterPhotos;
        this.fileStore = fileStore;
    }

    @Transactional(readOnly = true)
    public CasePage list(CurrentUser user, CaseStatus status, Long cursor, int size) {
        if (user.agencyId() == null) {
            throw new NotFoundException("No agency is linked to this account.");
        }
        long agencyId = user.agencyId();
        int pageSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        long beforeId = cursor == null ? Long.MAX_VALUE : cursor;
        PageRequest limit = PageRequest.of(0, pageSize + 1);

        List<IssueCase> rows;
        if (user.role() == Role.TECHNICIAN) {
            rows = status == null
                    ? cases.pageForAssignee(agencyId, user.id(), beforeId, limit)
                    : cases.pageForAssigneeByStatus(agencyId, user.id(), status, beforeId, limit);
        } else {
            rows = status == null
                    ? cases.pageForAgency(agencyId, beforeId, limit)
                    : cases.pageForAgencyByStatus(agencyId, status, beforeId, limit);
        }

        boolean hasMore = rows.size() > pageSize;
        List<IssueCase> pageRows = hasMore ? rows.subList(0, pageSize) : rows;
        List<CaseSummary> items = pageRows.stream().map(CaseSummary::of).toList();
        Long next = hasMore ? pageRows.get(pageRows.size() - 1).getId() : null;
        return new CasePage(items, next);
    }

    @Transactional(readOnly = true)
    public StoredPhoto beforePhoto(CurrentUser user, long caseId, long photoId) {
        IssueCase c = access.load(user, caseId);
        return evidence.beforePhoto(c.getId(), photoId)
                .orElseThrow(() -> new NotFoundException("Photo not found."));
    }

    @Transactional(readOnly = true)
    public StoredPhoto afterPhoto(CurrentUser user, long caseId) {
        IssueCase c = access.load(user, caseId);
        CaseAfterPhoto photo = afterPhotos.findFirstByCaseIdOrderByIdDesc(c.getId())
                .orElseThrow(() -> new NotFoundException("Photo not found."));
        return new StoredPhoto(fileStore.read(photo.getStorageKey()), photo.getContentType());
    }
}
