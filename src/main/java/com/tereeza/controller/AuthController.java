package com.tereeza.controller;

import com.tereeza.dto.request.LoginRequest;
import com.tereeza.dto.request.RegisterRequest;
import com.tereeza.dto.response.AuthResponse;
import com.tereeza.dto.response.UserView;
import com.tereeza.config.TereezaProperties;
import com.tereeza.model.AppUser;
import com.tereeza.model.UserPrincipal;
import com.tereeza.service.AgencyDirectory;
import com.tereeza.service.AuthService;
import com.tereeza.service.RateLimiter;
import com.tereeza.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final RateLimiter rateLimiter;
    private final AgencyDirectory agencies;
    private final TereezaProperties.Limits limits;

    AuthController(AuthService authService, JwtService jwtService,
                   RateLimiter rateLimiter, AgencyDirectory agencies, TereezaProperties properties) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
        this.agencies = agencies;
        this.limits = properties.limits();
    }

    @PostMapping("/register")
    ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        rateLimiter.hit("register-ip", http.getRemoteAddr(), limits.loginsPerIpPerHour(), Duration.ofHours(1));
        AppUser user = authService.registerReporter(request);
        return signedIn(user, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        rateLimiter.hit("login-ip", http.getRemoteAddr(), limits.loginsPerIpPerHour(), Duration.ofHours(1));
        return signedIn(authService.login(request), HttpStatus.OK);
    }

    @GetMapping("/me")
    UserView me(@AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = principal.getUser();
        return UserView.of(user, agencies.find(user.getAgencyId()).orElse(null));
    }

    private ResponseEntity<AuthResponse> signedIn(AppUser user, HttpStatus status) {
        UserView view = UserView.of(user, agencies.find(user.getAgencyId()).orElse(null));
        return ResponseEntity.status(status).body(new AuthResponse(jwtService.generateToken(user), view));
    }
}
