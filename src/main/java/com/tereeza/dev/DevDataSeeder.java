package com.tereeza.dev;

import com.tereeza.config.TereezaProperties;
import com.tereeza.security.Role;
import com.tereeza.user.AppUser;
import com.tereeza.user.UserRepository;
import java.time.Clock;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UserRepository users;
    private final JdbcClient jdbc;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final String password;

    DevDataSeeder(UserRepository users, JdbcClient jdbc, PasswordEncoder encoder, Clock clock,
                  TereezaProperties properties) {
        this.users = users;
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.clock = clock;
        this.password = properties.dev().seedPassword();
    }

    @Override
    public void run(String... args) {
        seed("admin@tereeza.local", "Platform Admin", Role.ADMIN, null);
        Map<String, String> agencyAdmins = Map.of(
                "NWSC", "nwsc.admin@tereeza.local",
                "UEDCL", "uedcl.admin@tereeza.local",
                "UNRA", "unra.admin@tereeza.local");
        agencyAdmins.forEach((code, email) -> {
            Long agencyId = jdbc.sql("select id from agency where code = :code")
                    .param("code", code).query(Long.class).single();
            seed(email, code + " Admin", Role.AGENCY_ADMIN, agencyId);
            String prefix = code.toLowerCase();
            seed(prefix + ".supervisor@tereeza.local", code + " Supervisor", Role.SUPERVISOR, agencyId);
            seed(prefix + ".tech@tereeza.local", code + " Technician", Role.TECHNICIAN, agencyId);
        });
    }

    private void seed(String email, String name, Role role, Long agencyId) {
        if (users.emailTaken(email)) {
            return;
        }
        users.save(AppUser.create(email, name, null, encoder.encode(password), role, agencyId, clock.instant()));
        log.info("Seeded dev account {}", email);
    }
}
