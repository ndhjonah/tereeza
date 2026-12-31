package com.tereeza.controller;

import com.tereeza.dto.response.CaseDetail;
import com.tereeza.dto.response.CasePage;
import com.tereeza.storage.StoredPhoto;
import com.tereeza.model.CaseStatus;
import com.tereeza.auth.CurrentUser;
import com.tereeza.service.CaseWorkflowService;
import com.tereeza.service.StaffCaseService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.tereeza.model.UserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff/cases")
class StaffCaseController {

    private final StaffCaseService service;
    private final CaseWorkflowService workflow;

    StaffCaseController(StaffCaseService service, CaseWorkflowService workflow) {
        this.service = service;
        this.workflow = workflow;
    }

    @GetMapping
    CasePage list(@AuthenticationPrincipal UserPrincipal principal,
                  @RequestParam(required = false) CaseStatus status,
                  @RequestParam(required = false) Long cursor,
                  @RequestParam(defaultValue = "25") int size) {
        return service.list(CurrentUser.from(principal), status, cursor, size);
    }

    @GetMapping("/{id}")
    CaseDetail detail(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id) {
        return workflow.detail(CurrentUser.from(principal), id);
    }

    @GetMapping("/{id}/photos/before/{photoId}")
    ResponseEntity<byte[]> beforePhoto(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                                       @PathVariable long photoId) {
        return image(service.beforePhoto(CurrentUser.from(principal), id, photoId));
    }

    @GetMapping("/{id}/photos/after")
    ResponseEntity<byte[]> afterPhoto(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id) {
        return image(service.afterPhoto(CurrentUser.from(principal), id));
    }

    private static ResponseEntity<byte[]> image(StoredPhoto photo) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .body(photo.content());
    }
}
