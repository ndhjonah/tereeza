package com.tereeza.user;

import com.tereeza.reference.AgencyInfo;

public record UserView(String fullName, String role, String agencyCode, String agencyName) {

    static UserView of(AppUser user, AgencyInfo agency) {
        return new UserView(user.getFullName(), user.getRole().name(),
                agency == null ? null : agency.code(), agency == null ? null : agency.name());
    }
}
