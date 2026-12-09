package com.tereeza.security;

import com.tereeza.config.TereezaProperties;
import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class AuthCookies {

    public static final String NAME = "TRZ_AUTH";

    private final TereezaProperties.Security security;

    AuthCookies(TereezaProperties properties) {
        this.security = properties.security();
    }

    public ResponseCookie issue(String token) {
        return base(token).maxAge(Duration.ofMinutes(security.tokenMinutes())).build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(security.cookieSecure())
                .sameSite("Strict")
                .path("/");
    }
}
