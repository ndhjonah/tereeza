package com.tereeza.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record TrackingView(
        String status,
        String statusLabel,
        String problemType,
        String district,
        Instant reportedAt,
        Instant lastUpdatedAt,
        LocalDate targetDate,
        String rejectionReason) {
}
