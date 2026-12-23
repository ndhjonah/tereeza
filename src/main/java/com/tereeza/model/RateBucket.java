package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "rate_bucket", uniqueConstraints = @UniqueConstraint(
        name = "uq_rate_bucket_key_window", columnNames = {"key_hash", "window_start"}))
public class RateBucket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "key_hash", nullable = false, length = 64)
    private String keyHash;

    @Column(name = "window_start", nullable = false)
    private Instant windowStart;

    @Column(nullable = false)
    private int hits;

    protected RateBucket() {
    }

    public String getKeyHash() {
        return keyHash;
    }

    public Instant getWindowStart() {
        return windowStart;
    }

    public int getHits() {
        return hits;
    }
}
