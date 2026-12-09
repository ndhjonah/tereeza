package com.tereeza.security;

import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(long id, Role role, Long agencyId) {

    public static CurrentUser from(Jwt jwt) {
        Number agency = jwt.getClaim("agencyId");
        Long agencyId = agency == null ? null : agency.longValue();
        return new CurrentUser(Long.parseLong(jwt.getSubject()), Role.valueOf(jwt.getClaimAsString("role")), agencyId);
    }
}
