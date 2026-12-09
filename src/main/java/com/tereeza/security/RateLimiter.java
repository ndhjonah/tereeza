package com.tereeza.security;

import com.tereeza.common.Hmac;
import com.tereeza.common.TooManyRequestsException;
import com.tereeza.config.TereezaProperties;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class RateLimiter {

    private static final Duration RETENTION = Duration.ofDays(1);

    private final JdbcClient jdbc;
    private final Clock clock;
    private final byte[] pepper;

    RateLimiter(JdbcClient jdbc, Clock clock, TereezaProperties properties) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.pepper = properties.security().codePepper().getBytes(StandardCharsets.UTF_8);
    }

    public void hit(String scope, String subject, int maxHits, Duration window) {
        Instant now = clock.instant();
        long windowSeconds = window.toSeconds();
        Instant windowStart = Instant.ofEpochSecond(now.getEpochSecond() / windowSeconds * windowSeconds);
        String key = Hmac.sha256Hex(pepper, scope + '|' + subject);

        Integer hits = jdbc.sql("""
                        insert into rate_bucket (key_hash, window_start, hits)
                        values (:key, :start, 1)
                        on conflict (key_hash, window_start)
                        do update set hits = rate_bucket.hits + 1
                        returning hits
                        """)
                .param("key", key)
                .param("start", Timestamp.from(windowStart))
                .query(Integer.class)
                .single();

        if (hits > maxHits) {
            long retryAfter = Duration.between(now, windowStart.plus(window)).toSeconds() + 1;
            throw new TooManyRequestsException(retryAfter);
        }
    }

    @Scheduled(fixedDelayString = "PT1H", initialDelayString = "PT5M")
    void purgeOldBuckets() {
        jdbc.sql("delete from rate_bucket where window_start < :cutoff")
                .param("cutoff", Timestamp.from(clock.instant().minus(RETENTION)))
                .update();
    }
}
