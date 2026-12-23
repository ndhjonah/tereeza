package com.tereeza.controller;

import com.tereeza.auth.CurrentUser;
import com.tereeza.dto.request.AgencyAdminRequest;
import com.tereeza.dto.request.StaffRequest;
import com.tereeza.dto.request.StatusRequest;
import com.tereeza.dto.response.AccountResponse;
import com.tereeza.model.UserPrincipal;
import com.tereeza.service.AccountAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
class AdminAccountController {

    private final AccountAdminService service;

    AdminAccountController(AccountAdminService service) {
        this.service = service;
    }

    @GetMapping("/agency-admins")
    List<AccountResponse> agencyAdmins(@RequestParam(required = false) Long agencyId) {
        return service.listAgencyAdmins(agencyId);
    }

    @PostMapping("/agency-admins")
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse createAgencyAdmin(@Valid @RequestBody AgencyAdminRequest request) {
        return service.createAgencyAdmin(request);
    }

    @PatchMapping("/agency-admins/{id}/status")
    AccountResponse agencyAdminStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return service.setAgencyAdminEnabled(id, request.active());
    }

    @GetMapping("/staff")
    List<AccountResponse> staff(@AuthenticationPrincipal UserPrincipal principal) {
        return service.listStaff(CurrentUser.from(principal));
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse createStaff(@AuthenticationPrincipal UserPrincipal principal,
                                @Valid @RequestBody StaffRequest request) {
        return service.createStaff(CurrentUser.from(principal), request);
    }

    @PatchMapping("/staff/{id}/status")
    AccountResponse staffStatus(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long id,
                                @RequestBody StatusRequest request) {
        return service.setStaffEnabled(CurrentUser.from(principal), id, request.active());
    }
}
