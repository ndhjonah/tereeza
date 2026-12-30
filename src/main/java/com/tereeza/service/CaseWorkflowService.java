package com.tereeza.service;

import com.tereeza.dto.request.AssignRequest;
import com.tereeza.dto.response.CaseDetail;
import com.tereeza.dto.request.CloseCaseRequest;
import com.tereeza.dto.request.NoteRequest;
import com.tereeza.dto.request.RejectRequest;
import com.tereeza.dto.request.ReopenRequest;
import com.tereeza.config.TereezaProperties;
import com.tereeza.exception.ConflictException;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.exception.ForbiddenException;
import com.tereeza.model.AppUser;
import com.tereeza.model.CaseAfterPhoto;
import com.tereeza.model.CaseEvent;
import com.tereeza.model.CaseStatus;
import com.tereeza.model.EventType;
import com.tereeza.model.IssueCase;
import com.tereeza.repository.CaseAfterPhotoRepository;
import com.tereeza.repository.CaseEventRepository;
import com.tereeza.auth.CurrentUser;
import com.tereeza.storage.FileStore;
import com.tereeza.storage.PhotoValidator;
import com.tereeza.storage.ValidatedPhoto;
import com.tereeza.util.Geo;
import com.tereeza.util.TextCleaner;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CaseWorkflowService {

    private static final ZoneId UGANDA = ZoneId.of("Africa/Kampala");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH);

    private final CaseAccess access;
    private final CaseDetailAssembler assembler;
    private final CaseEventRepository events;
    private final CaseAfterPhotoRepository afterPhotos;
    private final StaffDirectory staff;
    private final PhotoValidator photoValidator;
    private final FileStore fileStore;
    private final Clock clock;
    private final TereezaProperties.Limits limits;

    CaseWorkflowService(CaseAccess access, CaseDetailAssembler assembler, CaseEventRepository events,
                        CaseAfterPhotoRepository afterPhotos, StaffDirectory staff, PhotoValidator photoValidator,
                        FileStore fileStore, Clock clock, TereezaProperties properties) {
        this.access = access;
        this.assembler = assembler;
        this.events = events;
        this.afterPhotos = afterPhotos;
        this.staff = staff;
        this.photoValidator = photoValidator;
        this.fileStore = fileStore;
        this.clock = clock;
        this.limits = properties.limits();
    }

    @Transactional(readOnly = true)
    public CaseDetail detail(CurrentUser user, long caseId) {
        return assembler.assemble(user, access.load(user, caseId));
    }

    @Transactional
    public CaseDetail assign(CurrentUser user, long caseId, AssignRequest request) {
        requireManager(user);
        IssueCase c = access.load(user, caseId);

        LocalDate today = today();
        if (request.targetDate().isBefore(today)) {
            throw new FieldValidationException("targetDate", "Choose today or a later date");
        }
        if (request.targetDate().isAfter(today.plusYears(1))) {
            throw new FieldValidationException("targetDate", "Choose a date within the next year");
        }
        AppUser technician = staff.requireTechnician(user.agencyId(), request.technicianId());

        Instant now = clock.instant();
        assignCase(c, technician.getId(), request.targetDate(), now);
        record(c, user, EventType.ASSIGNED,
                "Assigned to " + technician.getFullName() + ", target date " + request.targetDate().format(LONG_DATE), now);
        return assembler.assemble(user, c);
    }

    @Transactional
    public CaseDetail reject(CurrentUser user, long caseId, RejectRequest request) {
        requireManager(user);
        IssueCase c = access.load(user, caseId);
        String reason = requireText("reason", request.reason());

        Instant now = clock.instant();
        rejectCase(c, reason, now);
        record(c, user, EventType.REJECTED, reason, now);
        return assembler.assemble(user, c);
    }

    @Transactional
    public CaseDetail reopen(CurrentUser user, long caseId, ReopenRequest request) {
        requireManager(user);
        IssueCase c = access.load(user, caseId);
        String reason = requireText("reason", request.reason());

        Instant now = clock.instant();
        reopenCase(c, now);
        record(c, user, EventType.REOPENED, reason, now);
        return assembler.assemble(user, c);
    }

    @Transactional
    public CaseDetail addNote(CurrentUser user, long caseId, NoteRequest request) {
        IssueCase c = access.load(user, caseId);
        if (!CaseActions.allowedFor(user, c).contains(CaseActions.ADD_NOTE)) {
            throw new ForbiddenException("You cannot add a note to this case.");
        }
        Instant now = clock.instant();
        record(c, user, EventType.NOTE_ADDED, requireText("note", request.note()), now);
        c.setUpdatedAt(now);
        return assembler.assemble(user, c);
    }

    @Transactional
    public CaseDetail close(CurrentUser user, long caseId, CloseCaseRequest request, MultipartFile photo) {
        IssueCase c = access.load(user, caseId);
        if (!CaseActions.allowedFor(user, c).contains(CaseActions.CLOSE)) {
            requireStatus(c, "closed", CaseStatus.BEING_FIXED);
            throw new ForbiddenException("You cannot close this case.");
        }

        ValidatedPhoto valid = photoValidator.validateRequired(photo, "photo");
        double distance = Geo.distanceMetres(c.getLatitude(), c.getLongitude(),
                request.latitude(), request.longitude());
        if (distance > limits.afterPhotoRadiusMetres()) {
            throw new FieldValidationException("photo",
                    "The photo must be taken within " + limits.afterPhotoRadiusMetres() + " metres of the problem");
        }

        Instant now = clock.instant();
        String key = fileStore.save(valid.content(), valid.type().extension());
        try {
            afterPhotos.save(CaseAfterPhoto.of(c.getId(), user.id(), key, valid.type().contentType(),
                    valid.content().length, request.latitude(), request.longitude(), distance, now));
            markFixed(c, now);
            String note = TextCleaner.clean(request.note());
            record(c, user, EventType.FIXED, note == null ? "Marked as fixed" : note, now);
        } catch (RuntimeException e) {
            fileStore.delete(key);
            throw e;
        }
        return assembler.assemble(user, c);
    }

    private void assignCase(IssueCase c, long technicianId, LocalDate target, Instant now) {
        requireStatus(c, "assigned", CaseStatus.SENT_TO_OFFICE, CaseStatus.BEING_FIXED);
        c.setAssigneeId(technicianId);
        c.setTargetDate(target);
        c.setStatus(CaseStatus.BEING_FIXED);
        markFirstResponse(c, now);
        c.setUpdatedAt(now);
    }

    private void rejectCase(IssueCase c, String reason, Instant now) {
        requireStatus(c, "rejected", CaseStatus.SENT_TO_OFFICE, CaseStatus.BEING_FIXED);
        c.setStatus(CaseStatus.NOT_ACCEPTED);
        c.setRejectionReason(reason);
        c.setClosedAt(now);
        markFirstResponse(c, now);
        c.setUpdatedAt(now);
    }

    private void markFixed(IssueCase c, Instant now) {
        requireStatus(c, "closed", CaseStatus.BEING_FIXED);
        c.setStatus(CaseStatus.FIXED);
        c.setClosedAt(now);
        c.setUpdatedAt(now);
    }

    private void reopenCase(IssueCase c, Instant now) {
        requireStatus(c, "reopened", CaseStatus.FIXED, CaseStatus.NOT_ACCEPTED);
        c.setStatus(CaseStatus.SENT_TO_OFFICE);
        c.setAssigneeId(null);
        c.setTargetDate(null);
        c.setRejectionReason(null);
        c.setClosedAt(null);
        c.setUpdatedAt(now);
    }

    private void markFirstResponse(IssueCase c, Instant now) {
        if (c.getFirstResponseAt() == null) {
            c.setFirstResponseAt(now);
        }
    }

    private static void requireStatus(IssueCase c, String action, CaseStatus... allowed) {
        for (CaseStatus candidate : allowed) {
            if (candidate == c.getStatus()) {
                return;
            }
        }
        throw new ConflictException("A case that is \"" + c.getStatus().label().toLowerCase(Locale.ROOT)
                + "\" cannot be " + action + ".");
    }

    private void record(IssueCase c, CurrentUser user, EventType type, String detail, Instant now) {
        events.save(CaseEvent.of(c.getId(), user.id(), type, detail, now));
    }

    private void requireManager(CurrentUser user) {
        if (!CaseActions.isManager(user)) {
            throw new ForbiddenException("Only a supervisor or agency admin can do this.");
        }
    }

    private static String requireText(String field, String raw) {
        String cleaned = TextCleaner.clean(raw);
        if (cleaned == null) {
            throw new FieldValidationException(field, "This cannot be empty");
        }
        return cleaned;
    }

    private LocalDate today() {
        return clock.instant().atZone(UGANDA).toLocalDate();
    }


}
