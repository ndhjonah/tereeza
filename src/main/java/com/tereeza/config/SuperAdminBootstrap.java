package com.tereeza.config;

import com.tereeza.model.AppUser;
import com.tereeza.model.Role;
import com.tereeza.repository.UserRepository;
import java.time.Clock;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2)
class SuperAdminBootstrap implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminBootstrap.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final TereezaProperties.Bootstrap bootstrap;

    SuperAdminBootstrap(UserRepository users, PasswordEncoder encoder, Clock clock, TereezaProperties properties) {
        this.users = users;
        this.encoder = encoder;
        this.clock = clock;
        this.bootstrap = properties.bootstrap();
    }

    @Override
    public void run(String... args) {
        if (bootstrap == null || isBlank(bootstrap.adminEmail()) || isBlank(bootstrap.adminPassword())) {
            log.warn("No bootstrap super admin is configured. Set BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD.");
            return;
        }
        String email = bootstrap.adminEmail().strip().toLowerCase(Locale.ROOT);
        if (users.emailTaken(email)) {
            return;
        }
        if (bootstrap.adminPassword().length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "tereeza.bootstrap.admin-password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        users.save(AppUser.create(email, "System Admin", null, encoder.encode(bootstrap.adminPassword()),
                Role.ADMIN, null, clock.instant()));
        log.info("Created the bootstrap super admin {}", email);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
