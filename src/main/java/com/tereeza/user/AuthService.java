package com.tereeza.user;

import com.tereeza.common.AuthenticationFailedException;
import com.tereeza.common.ConflictException;
import com.tereeza.common.FieldValidationException;
import com.tereeza.common.TextCleaner;
import com.tereeza.config.TereezaProperties;
import com.tereeza.security.Role;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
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

    private final String decoyHash;

    AuthService(UserRepository users, PasswordEncoder encoder, Clock clock, TereezaProperties properties) {
        this.users = users;
        this.encoder = encoder;
        this.clock = clock;
        this.security = properties.security();
        this.decoyHash = encoder.encode("decoy-password-never-used");
    }

    @Transactional
    public AppUser registerReporter(RegisterRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        requireBcryptSafe(request.password());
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
        Instant now = clock.instant();
        AppUser user = users.findByEmail(request.email().strip()).orElse(null);

        if (user == null) {
            encoder.matches(request.password(), decoyHash);
            throw new AuthenticationFailedException();
        }
        if (user.isLocked(now) || !user.isEnabled()) {

            encoder.matches(request.password(), user.getPasswordHash());
            throw new AuthenticationFailedException();
        }
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            user.registerFailedLogin(security.maxFailedLogins(), Duration.ofMinutes(security.lockMinutes()), now);
            throw new AuthenticationFailedException();
        }
        user.clearFailedLogins();
        return user;
    }

    private static void requireBcryptSafe(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new FieldValidationException("password", "That password is too long");
        }
    }
}
