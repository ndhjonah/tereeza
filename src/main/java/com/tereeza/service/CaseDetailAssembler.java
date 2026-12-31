package com.tereeza.service;

import com.tereeza.dto.response.CaseDetail;
import com.tereeza.dto.response.EventView;
import com.tereeza.model.CaseEvent;
import com.tereeza.model.IssueCase;
import com.tereeza.repository.CaseAfterPhotoRepository;
import com.tereeza.repository.CaseEventRepository;
import com.tereeza.auth.CurrentUser;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class CaseDetailAssembler {

    private final StaffDirectory staff;
    private final CaseEvidence evidence;
    private final CaseEventRepository events;
    private final CaseAfterPhotoRepository afterPhotos;

    CaseDetailAssembler(StaffDirectory staff, CaseEvidence evidence, CaseEventRepository events,
                        CaseAfterPhotoRepository afterPhotos) {
        this.staff = staff;
        this.evidence = evidence;
        this.events = events;
        this.afterPhotos = afterPhotos;
    }

    CaseDetail assemble(CurrentUser user, IssueCase c) {
        List<CaseEvent> history = events.findByCaseIdOrderByIdAsc(c.getId());

        Set<Long> userIds = new HashSet<>();
        history.stream().map(CaseEvent::getActorUserId).filter(Objects::nonNull).forEach(userIds::add);
        if (c.getAssigneeId() != null) {
            userIds.add(c.getAssigneeId());
        }
        Map<Long, String> names = staff.names(userIds);

        List<EventView> eventViews = history.stream()
                .map(e -> new EventView(e.getType().name(), e.getType().label(), e.getDetail(),
                        e.getActorUserId() == null ? null : names.get(e.getActorUserId()), e.getCreatedAt()))
                .toList();

        return new CaseDetail(
                c.getId(),
                c.getProblemType().getLabel(),
                c.getProblemType().isUrgent(),
                c.getDistrict().getName(),
                c.getStatus().name(),
                c.getStatus().label(),
                c.getLatitude(),
                c.getLongitude(),
                c.getReportCount(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                c.getAssigneeId(),
                c.getAssigneeId() == null ? null : names.get(c.getAssigneeId()),
                c.getTargetDate(),
                c.getRejectionReason(),
                evidence.reports(c.getId()),
                evidence.beforePhotoIds(c.getId()),
                afterPhotos.existsByCaseId(c.getId()),
                eventViews,
                CaseActions.allowedFor(user, c));
    }
}
