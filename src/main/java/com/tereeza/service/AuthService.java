package com.tereeza.service;

import com.tereeza.dto.request.LoginRequest;
import com.tereeza.dto.request.RegisterRequest;
import com.tereeza.config.TereezaProperties;
import com.tereeza.exception.AuthenticationFailedException;
import com.tereeza.exception.ConflictException;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.model.AppUser;
import com.tereeza.model.Role;
import com.tereeza.repository.UserRepository;
import com.tereeza.util.PhoneNumbers;
import com.tereeza.util.TextCleaner;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final TereezaProperties.Security security;
    private final AuthenticationManager authenticationManager;

    AuthService(UserRepository users, PasswordEncoder encoder, Clock clock, TereezaProperties properties,
                AuthenticationManager authenticationManager) {
        this.users = users;
        this.encoder = encoder;
        this.clock = clock;
        this.security = properties.security();
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AppUser registerReporter(RegisterRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        requireBcryptSafe(request.password());
        requirePhone(request.phone());
        if (users.emailTaken(email)) {
            throw new ConflictException("That email is already registered.");
        }
        AppUser user = AppUser.create(
                email,
                TextCleaner.clean(request.fullName()),
                PhoneNumbers.normalise(request.phone()),
                encoder.encode(request.password()),
                Role.REPORTER,
                null,
                clock.instant());
        return users.save(user);
    }

    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    public AppUser login(LoginRequest request) {
        String email = request.email().strip();
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException e) {
            users.findByEmail(email).ifPresent(this::recordFailedLogin);
            throw new AuthenticationFailedException();
        } catch (AccountStatusException e) {
            throw new AuthenticationFailedException();
        }
        AppUser user = users.findByEmail(email).orElseThrow(AuthenticationFailedException::new);
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        return user;
    }

    private void recordFailedLogin(AppUser user) {
        Instant now = clock.instant();
        user.setFailedAttempts(user.getFailedAttempts() + 1);
        if (user.getFailedAttempts() >= security.maxFailedLogins()) {
            user.setLockedUntil(now.plus(Duration.ofMinutes(security.lockMinutes())));
            user.setFailedAttempts(0);
        }
    }

    private static void requirePhone(String phone) {
        if (!PhoneNumbers.isValid(phone)) {
            throw new FieldValidationException("phone", "Enter a Ugandan mobile number such as 0772123456");
        }
    }

    private static void requireBcryptSafe(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new FieldValidationException("password", "That password is too long");
        }
    }
}
