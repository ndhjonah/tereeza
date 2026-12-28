package com.tereeza.service;

import com.tereeza.dto.response.TrackingView;
import com.tereeza.exception.NotFoundException;
import com.tereeza.model.IssueCase;
import com.tereeza.model.Report;
import com.tereeza.repository.ReportRepository;
import com.tereeza.util.TrackingCodes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackingService {
    private final ReportRepository reports;
    private final TrackingCodes trackingCodes;

    TrackingService(ReportRepository reports, TrackingCodes trackingCodes) {
        this.reports = reports;
        this.trackingCodes = trackingCodes;
    }

    @Transactional(readOnly = true)
    public TrackingView lookup(String rawCode) {
        Report report = TrackingCodes.normalise(rawCode)
                .map(trackingCodes::hash)
                .flatMap(reports::findForTracking)
                .orElseThrow(() -> new NotFoundException("We could not find a report with that code."));

        IssueCase issueCase = report.getIssueCase();
        return new TrackingView(
                issueCase.getStatus().name(),
                issueCase.getStatus().label(),
                issueCase.getProblemType().getLabel(),
                issueCase.getDistrict().getName(),
                report.getCreatedAt(),
                issueCase.getUpdatedAt(),
                issueCase.getTargetDate(),
                issueCase.getRejectionReason());
    }
}
