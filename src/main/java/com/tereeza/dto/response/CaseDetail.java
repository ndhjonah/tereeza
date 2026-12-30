package com.tereeza.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CaseDetail(
        long id,
        String problemType,
        boolean urgent,
        String district,
        String status,
        String statusLabel,
        double latitude,
        double longitude,
        int reportCount,
        Instant createdAt,
        Instant updatedAt,
        Long assigneeId,
        String assigneeName,
        LocalDate targetDate,
        String rejectionReason,
        List<ReportNote> reports,
        List<Long> beforePhotoIds,
        boolean hasAfterPhoto,
        List<EventView> history,
        List<String> allowedActions) {
}
