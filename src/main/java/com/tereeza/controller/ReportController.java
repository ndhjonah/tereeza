package com.tereeza.controller;

import com.tereeza.dto.request.NewReportRequest;
import com.tereeza.dto.response.Receipt;
import com.tereeza.config.TereezaProperties;
import com.tereeza.model.Role;
import com.tereeza.auth.CurrentUser;
import com.tereeza.service.RateLimiter;
import com.tereeza.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.tereeza.model.UserPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/reports")
class ReportController {

    private static final Duration HOUR = Duration.ofHours(1);

    private final ReportService reportService;
    private final RateLimiter rateLimiter;
    private final TereezaProperties.Limits limits;

    ReportController(ReportService reportService, RateLimiter rateLimiter, TereezaProperties properties) {
        this.reportService = reportService;
        this.rateLimiter = rateLimiter;
        this.limits = properties.limits();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    Receipt submit(@Valid @RequestPart("report") NewReportRequest report,
                   @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
                   @RequestHeader(value = "X-Device-Id", required = false) UUID deviceId,
                   @AuthenticationPrincipal UserPrincipal principal,
                   HttpServletRequest http) {

        CurrentUser user = principal == null ? null : CurrentUser.from(principal);
        Long reporterId = user != null && user.role() == Role.REPORTER ? user.id() : null;

        rateLimiter.hit("report-ip", http.getRemoteAddr(), limits.reportsPerIpPerHour(), HOUR);
        String actor = reporterId != null ? "user:" + reporterId : deviceId != null ? "device:" + deviceId : null;
        if (actor != null) {
            rateLimiter.hit("report-actor", actor, limits.reportsPerActorPerHour(), HOUR);
        }
        return reportService.submit(report, photos, reporterId);
    }
}