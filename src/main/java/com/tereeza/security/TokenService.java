package com.tereeza.security;

import com.tereeza.config.TereezaProperties;
import com.tereeza.user.AppUser;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration lifetime;

    TokenService(JwtEncoder encoder, Clock clock, TereezaProperties properties) {
        this.encoder = encoder;
        this.clock = clock;
        this.lifetime = Duration.ofMinutes(properties.security().tokenMinutes());
    }

    public String issueFor(AppUser user) {
        Instant now = clock.instant();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.ISSUER)
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .claim("role", user.getRole().name());
        if (user.getAgencyId() != null) {
            claims.claim("agencyId", user.getAgencyId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
