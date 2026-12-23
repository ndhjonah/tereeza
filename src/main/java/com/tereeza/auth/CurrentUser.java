package com.tereeza.auth;

import com.tereeza.model.Role;
import com.tereeza.model.UserPrincipal;

public record CurrentUser(long id, Role role, Long agencyId) {

    public static CurrentUser from(UserPrincipal principal) {
        return new CurrentUser(principal.getId(), principal.getRole(), principal.getAgencyId());
    }
}
