package com.tereeza.user;

import com.tereeza.common.AuthenticationFailedException;
import com.tereeza.config.TereezaProperties;
import com.tereeza.reference.AgencyDirectory;
import com.tereeza.security.AuthCookies;
import com.tereeza.security.RateLimiter;
import com.tereeza.security.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;
    private final TokenService tokens;
    private final AuthCookies cookies;
    private final RateLimiter rateLimiter;
    private final UserRepository users;
    private final AgencyDirectory agencies;
    private final TereezaProperties.Limits limits;

    AuthController(AuthService authService, TokenService tokens, AuthCookies cookies,
                   RateLimiter rateLimiter, UserRepository users, AgencyDirectory agencies,
                   TereezaProperties properties) {
        this.authService = authService;
        this.tokens = tokens;
        this.cookies = cookies;
        this.rateLimiter = rateLimiter;
        this.users = users;
        this.agencies = agencies;
        this.limits = properties.limits();
    }

    @PostMapping("/register")
    ResponseEntity<UserView> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        rateLimiter.hit("register-ip", http.getRemoteAddr(), limits.loginsPerIpPerHour(), Duration.ofHours(1));
        AppUser user = authService.registerReporter(request);
        return signedIn(user, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    ResponseEntity<UserView> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        rateLimiter.hit("login-ip", http.getRemoteAddr(), limits.loginsPerIpPerHour(), Duration.ofHours(1));
        return signedIn(authService.login(request), HttpStatus.OK);
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clear().toString())
                .build();
    }

    @GetMapping("/me")
    UserView me(@AuthenticationPrincipal Jwt jwt) {
        long id = Long.parseLong(jwt.getSubject());
        return users.findById(id).map(u -> UserView.of(u, agencies.find(u.getAgencyId()).orElse(null)))
                .orElseThrow(AuthenticationFailedException::new);
    }

    private ResponseEntity<UserView> signedIn(AppUser user, HttpStatus status) {
        String cookie = cookies.issue(tokens.issueFor(user)).toString();
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie)
                .body(UserView.of(user, agencies.find(user.getAgencyId()).orElse(null)));
    }
}
