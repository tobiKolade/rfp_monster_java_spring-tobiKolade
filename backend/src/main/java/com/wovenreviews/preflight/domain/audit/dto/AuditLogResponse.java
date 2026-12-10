package com.wovenreviews.preflight.domain.audit.dto;

import com.wovenreviews.preflight.domain.audit.AuditLog;
import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        String entityType,
        UUID entityId,
        String action,
        UUID actorId,
        String actorName,
        Instant occurredAt,
        String changes) {

    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityType(),
                log.getEntityId(),
                log.getAction(),
                log.getActorId(),
                log.getActorName(),
                log.getOccurredAt(),
                log.getChanges());
    }
}
