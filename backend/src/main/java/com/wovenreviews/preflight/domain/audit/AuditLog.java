package com.wovenreviews.preflight.domain.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Immutable record of a high-stakes change in the system.
 *
 * <p>Every meaningful mutation on an RFP or Proposal writes one row here. The row is
 * never updated or deleted — this is the forensic log Priya asked for.
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    /** Class of the entity being audited: "RFP", "PROPOSAL". */
    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    /** PK of the entity being audited. */
    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    /**
     * What happened: CREATED, STATUS_CHANGED, ITEM_ADDED, ITEM_REMOVED,
     * SUBMITTED, SUBMITTED_PENDING_APPROVAL, APPROVED, REJECTED, REOPENED_FOR_REVISION.
     */
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "actor_id")
    private UUID actorId;

    @Column(name = "actor_name", length = 100)
    private String actorName;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    /**
     * JSON text snapshot of what changed, e.g.
     * {@code {"status":{"from":"DRAFT","to":"PENDING_APPROVAL"},"maxDiscountPct":"0.2500"}}
     */
    @Column(name = "changes")
    private String changes;

    @PrePersist
    protected void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (occurredAt == null) occurredAt = Instant.now();
    }
}
