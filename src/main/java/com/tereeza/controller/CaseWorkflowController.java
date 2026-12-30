package com.tereeza.controller;

import com.tereeza.dto.request.AssignRequest;
import com.tereeza.dto.response.CaseDetail;
import com.tereeza.dto.request.CloseCaseRequest;
import com.tereeza.dto.request.NoteRequest;
import com.tereeza.dto.request.RejectRequest;
import com.tereeza.dto.request.ReopenRequest;
import com.tereeza.auth.CurrentUser;
import com.tereeza.service.CaseWorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.tereeza.model.UserPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/staff/cases/{id}")
class CaseWorkflowController {

    private final CaseWorkflowService workflow;

    CaseWorkflowController(CaseWorkflowService workflow) {
        this.workflow = workflow;
    }

    @PostMapping("/assign")
    CaseDetail assign(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                      @Valid @RequestBody AssignRequest request) {
        return workflow.assign(CurrentUser.from(principal), id, request);
    }

    @PostMapping("/reject")
    CaseDetail reject(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                      @Valid @RequestBody RejectRequest request) {
        return workflow.reject(CurrentUser.from(principal), id, request);
    }

    @PostMapping("/reopen")
    CaseDetail reopen(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                      @Valid @RequestBody ReopenRequest request) {
        return workflow.reopen(CurrentUser.from(principal), id, request);
    }

    @PostMapping("/notes")
    CaseDetail addNote(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                       @Valid @RequestBody NoteRequest request) {
        return workflow.addNote(CurrentUser.from(principal), id, request);
    }

    @PostMapping(value = "/close", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CaseDetail close(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                     @Valid @RequestPart("close") CloseCaseRequest request,
                     @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return workflow.close(CurrentUser.from(principal), id, request, photo);
    }
}
