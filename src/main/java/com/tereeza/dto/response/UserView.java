package com.tereeza.dto.response;

import com.tereeza.model.AppUser;

public record UserView(String fullName, String role, String agencyCode, String agencyName) {

    public static UserView of(AppUser user, AgencyInfo agency) {
        return new UserView(user.getFullName(), user.getRole().name(),
                agency == null ? null : agency.code(), agency == null ? null : agency.name());
    }
}
