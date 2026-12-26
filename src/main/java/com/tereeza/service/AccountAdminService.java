package com.tereeza.service;

import com.tereeza.auth.CurrentUser;
import com.tereeza.dto.request.AgencyAdminRequest;
import com.tereeza.dto.request.StaffRequest;
import com.tereeza.dto.response.AccountResponse;
import com.tereeza.exception.ConflictException;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.exception.ForbiddenException;
import com.tereeza.exception.NotFoundException;
import com.tereeza.model.AppUser;
import com.tereeza.model.Role;
import com.tereeza.repository.AgencyRepository;
import com.tereeza.repository.UserRepository;
import com.tereeza.util.PhoneNumbers;
import com.tereeza.util.TextCleaner;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountAdminService {

    private static final int BCRYPT_MAX_BYTES = 72;
    private static final List<Role> STAFF_ROLES = List.of(Role.SUPERVISOR, Role.TECHNICIAN);

    private final UserRepository users;
    private final AgencyRepository agencies;
    private final PasswordEncoder encoder;
    private final Clock clock;

    AccountAdminService(UserRepository users, AgencyRepository agencies, PasswordEncoder encoder, Clock clock) {
        this.users = users;
        this.agencies = agencies;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Transactional
    public AccountResponse createAgencyAdmin(AgencyAdminRequest request) {
        boolean agencyIsActive = agencies.findById(request.agencyId()).map(a -> a.isActive()).orElse(false);
        if (!agencyIsActive) {
            throw new FieldValidationException("agencyId", "Choose an active agency");
        }
        return AccountResponse.of(save(request.email(), request.fullName(), request.phone(), request.password(),
                Role.AGENCY_ADMIN, request.agencyId()));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listAgencyAdmins(Long agencyId) {
        return users.findByRoleOrderByFullName(Role.AGENCY_ADMIN).stream()
                .filter(u -> agencyId == null || agencyId.equals(u.getAgencyId()))
                .map(AccountResponse::of)
                .toList();
    }

    @Transactional
    public AccountResponse setAgencyAdminEnabled(long id, boolean enabled) {
        AppUser user = users.findById(id)
                .filter(u -> u.getRole() == Role.AGENCY_ADMIN)
                .orElseThrow(() -> new NotFoundException("Agency admin not found."));
        user.setEnabled(enabled);
        return AccountResponse.of(user);
    }

    @Transactional
    public AccountResponse createStaff(CurrentUser actor, StaffRequest request) {
        long agencyId = requireAgency(actor);
        return AccountResponse.of(save(request.email(), request.fullName(), request.phone(), request.password(),
                staffRole(request.role()), agencyId));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listStaff(CurrentUser actor) {
        long agencyId = requireAgency(actor);
        return users.findByAgencyIdAndRoleInOrderByFullName(agencyId, STAFF_ROLES).stream()
                .map(AccountResponse::of)
                .toList();
    }

    @Transactional
    public AccountResponse setStaffEnabled(CurrentUser actor, long id, boolean enabled) {
        long agencyId = requireAgency(actor);
        AppUser user = users.findById(id)
                .filter(u -> STAFF_ROLES.contains(u.getRole()) && Long.valueOf(agencyId).equals(u.getAgencyId()))
                .orElseThrow(() -> new NotFoundException("Staff member not found."));
        user.setEnabled(enabled);
        return AccountResponse.of(user);
    }

    private static Role staffRole(String name) {
        String role = name.strip().toUpperCase(Locale.ROOT);
        if (role.equals("SUPERVISOR")) {
            return Role.SUPERVISOR;
        }
        if (role.equals("TECHNICIAN")) {
            return Role.TECHNICIAN;
        }
        throw new FieldValidationException("role", "Role must be SUPERVISOR or TECHNICIAN");
    }

    private long requireAgency(CurrentUser actor) {
        if (actor.agencyId() == null) {
            throw new ForbiddenException("Your account is not linked to an agency.");
        }
        return actor.agencyId();
    }

    private AppUser save(String rawEmail, String fullName, String phone, String password, Role role, long agencyId) {
        String email = rawEmail.strip().toLowerCase(Locale.ROOT);
        if (!PhoneNumbers.isValid(phone)) {
            throw new FieldValidationException("phone", "Enter a Ugandan mobile number such as 0772123456");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new FieldValidationException("password", "That password is too long");
        }
        if (users.emailTaken(email)) {
            throw new ConflictException("That email is already registered.");
        }
        return users.save(AppUser.create(email, TextCleaner.clean(fullName), PhoneNumbers.normalise(phone),
                encoder.encode(password), role, agencyId, clock.instant()));
    }
}
