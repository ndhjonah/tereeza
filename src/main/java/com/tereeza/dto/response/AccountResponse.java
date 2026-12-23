package com.tereeza.dto.response;

import com.tereeza.model.AppUser;

public record AccountResponse(long id, String fullName, String email, String phone, String role, Long agencyId,
                              boolean enabled) {

    public static AccountResponse of(AppUser u) {
        return new AccountResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole().name(),
                u.getAgencyId(), u.isEnabled());
    }
}
