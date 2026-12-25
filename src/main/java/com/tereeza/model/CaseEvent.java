package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "case_event", indexes = @Index(name = "idx_case_event_case", columnList = "case_id, id"))
public class CaseEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_id", nullable = false, updatable = false)
    private Long caseId;

    @Column(name = "actor_user_id", updatable = false)
    private Long actorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, updatable = false, length = 30)
    private EventType type;

    @Column(updatable = false, length = 500)
    private String detail;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CaseEvent() {
    }

    public Long getActorUserId() {
        return actorUserId;
    }

    public EventType getType() {
        return type;
    }
    public String getDetail() {
        return detail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static CaseEvent of(long caseId, Long actorUserId, EventType type, String detail, Instant now) {
        CaseEvent event = new CaseEvent();
        event.caseId = caseId;
        event.actorUserId = actorUserId;
        event.type = type;
        event.detail = detail;
        event.createdAt = now;
        return event;
    }

}
