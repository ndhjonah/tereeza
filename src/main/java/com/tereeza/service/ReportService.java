package com.tereeza.service;

import com.tereeza.dto.request.NewReportRequest;
import com.tereeza.dto.response.Receipt;
import com.tereeza.config.TereezaProperties;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.model.CaseEvent;
import com.tereeza.model.CaseStatus;
import com.tereeza.model.District;
import com.tereeza.model.EventType;
import com.tereeza.model.IssueCase;
import com.tereeza.model.ProblemType;
import com.tereeza.model.Report;
import com.tereeza.model.ReportPhoto;
import com.tereeza.repository.CaseEventRepository;
import com.tereeza.repository.DistrictRepository;
import com.tereeza.repository.IssueCaseRepository;
import com.tereeza.repository.ProblemTypeRepository;
import com.tereeza.repository.ReportPhotoRepository;
import com.tereeza.repository.ReportRepository;
import com.tereeza.storage.FileStore;
import com.tereeza.storage.PhotoValidator;
import com.tereeza.storage.ValidatedPhoto;
import com.tereeza.util.BoundingBox;
import com.tereeza.util.TextCleaner;
import com.tereeza.util.TrackingCodes;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ReportService {

    private static final int MAX_CODE_ATTEMPTS = 5;

    private final ReportRepository reports;
    private final ReportPhotoRepository photos;
    private final IssueCaseRepository cases;
    private final CaseEventRepository events;
    private final ProblemTypeRepository problemTypes;
    private final DistrictRepository districts;
    private final PhotoValidator photoValidator;
    private final TrackingCodes trackingCodes;
    private final FileStore fileStore;
    private final Clock clock;
    private final TereezaProperties.Limits limits;

    ReportService(ReportRepository reports, ReportPhotoRepository photos, IssueCaseRepository cases,
                  CaseEventRepository events, ProblemTypeRepository problemTypes, DistrictRepository districts,
                  PhotoValidator photoValidator, TrackingCodes trackingCodes, FileStore fileStore,
                  Clock clock, TereezaProperties properties) {
        this.reports = reports;
        this.photos = photos;
        this.cases = cases;
        this.events = events;
        this.problemTypes = problemTypes;
        this.districts = districts;
        this.photoValidator = photoValidator;
        this.trackingCodes = trackingCodes;
        this.fileStore = fileStore;
        this.clock = clock;
        this.limits = properties.limits();
    }

    @Transactional
    public Receipt submit(NewReportRequest request, List<MultipartFile> files, Long reporterId) {
        Optional<Report> alreadyReceived = reports.findBySubmissionId(request.submissionId());
        if (alreadyReceived.isPresent()) {
            return receiptFor(alreadyReceived.get());
        }

        List<ValidatedPhoto> validPhotos = photoValidator.validateAll(files);
        ProblemType type = problemTypes.findByCodeAndActiveTrue(request.problemTypeCode())
                .orElseThrow(() -> new FieldValidationException("problemTypeCode", "Unknown problem type"));
        District district = districts.findById(request.districtId())
                .filter(District::isActive)
                .orElseThrow(() -> new FieldValidationException("districtId", "Unknown district"));

        Instant now = clock.instant();
        List<String> storedKeys = new ArrayList<>();
        try {
            IssueCase issueCase = findOrOpenCase(type, district, request, now);
            Report report = saveReport(issueCase, request, reporterId, now);
            for (ValidatedPhoto photo : validPhotos) {
                String key = fileStore.save(photo.content(), photo.type().extension());
                storedKeys.add(key);
                photos.save(ReportPhoto.before(report.getId(), key, photo.type(), photo.content().length, now));
            }
            return receiptFor(report);
        } catch (RuntimeException e) {
            storedKeys.forEach(fileStore::delete);
            throw e;
        }
    }

    private IssueCase findOrOpenCase(ProblemType type, District district, NewReportRequest request, Instant now) {
        double lat = request.latitude();
        double lng = request.longitude();
        BoundingBox box = BoundingBox.around(lat, lng, limits.repeatRadiusMetres());
        Instant since = now.minus(Duration.ofDays(limits.repeatWindowDays()));

        Optional<IssueCase> existing = cases.findOpenNear(type.getId(), since, lat, lng,
                box.minLat(), box.maxLat(), box.minLng(), box.maxLng(), limits.repeatRadiusMetres());

        if (existing.isPresent()) {
            IssueCase issueCase = existing.get();
            cases.registerRepeat(issueCase.getId(), now);
            events.save(CaseEvent.of(issueCase.getId(), null, EventType.REPORT_JOINED, "Repeat report added", now));
            return issueCase;
        }
        IssueCase created = cases.save(newCase(type, district, lat, lng, now));
        events.save(CaseEvent.of(created.getId(), null, EventType.CASE_OPENED, "Case opened", now));
        return created;
    }

    private IssueCase newCase(ProblemType type, District district, double latitude, double longitude, Instant now) {
        IssueCase issueCase = new IssueCase();
        issueCase.setProblemType(type);
        issueCase.setDistrict(district);
        issueCase.setAgencyId(type.getAgencyId());
        issueCase.setLatitude(latitude);
        issueCase.setLongitude(longitude);
        issueCase.setStatus(type.getAgencyId() != null ? CaseStatus.SENT_TO_OFFICE : CaseStatus.RECEIVED);
        issueCase.setReportCount(1);
        issueCase.setCreatedAt(now);
        issueCase.setUpdatedAt(now);
        return issueCase;
    }

    private Report saveReport(IssueCase issueCase, NewReportRequest request, Long reporterId, Instant now) {
        UUID submissionId = request.submissionId();
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String hash = trackingCodes.hash(trackingCodes.generate(submissionId, attempt));
            if (!reports.existsByCodeHash(hash)) {
                Report report = Report.create(issueCase, submissionId, hash, attempt, reporterId,
                        TextCleaner.clean(request.landmark()), TextCleaner.clean(request.note()), now);
                return reports.save(report);
            }
        }
        throw new IllegalStateException("Could not find a free tracking code");
    }

    private Receipt receiptFor(Report report) {
        String code = trackingCodes.generate(report.getSubmissionId(), report.getCodeAttempt());
        return new Receipt(TrackingCodes.display(code), report.getIssueCase().getStatus().label());
    }
}