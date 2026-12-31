package com.tereeza.dto.response;

import com.tereeza.model.IssueCase;
import java.time.Instant;

public record CaseSummary(
        long id,
        String problemType,
        boolean urgent,
        String district,
        String status,
        String statusLabel,
        double latitude,
        double longitude,
        int reportCount,
        Instant createdAt) {

    public static CaseSummary of(IssueCase c) {
        return new CaseSummary(c.getId(), c.getProblemType().getLabel(), c.getProblemType().isUrgent(),
                c.getDistrict().getName(), c.getStatus().name(), c.getStatus().label(),
                c.getLatitude(), c.getLongitude(), c.getReportCount(), c.getCreatedAt());
    }
}
