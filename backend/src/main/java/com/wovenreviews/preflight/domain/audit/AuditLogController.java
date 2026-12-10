package com.wovenreviews.preflight.domain.audit;

import com.wovenreviews.preflight.domain.audit.dto.AuditLogResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only window into the audit trail.
 *
 * <p>Query by entity ({@code entityType + entityId}) to reconstruct the full history of one
 * RFP or Proposal.  Query by {@code actorId} to see everything a specific person did.
 * Omit all params for the latest 1000 events across the whole platform.
 */
@RestController
@RequestMapping("/api/v1/audit-log")
class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    List<AuditLogResponse> query(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(required = false) UUID actorId) {

        if (entityType != null && entityId != null) {
            return auditLogRepository
                    .findByEntityTypeAndEntityIdOrderByOccurredAtDesc(entityType, entityId)
                    .stream()
                    .map(AuditLogResponse::from)
                    .toList();
        }
        if (actorId != null) {
            return auditLogRepository
                    .findByActorIdOrderByOccurredAtDesc(actorId)
                    .stream()
                    .map(AuditLogResponse::from)
                    .toList();
        }
        return auditLogRepository.findAllByOrderByOccurredAtDesc().stream()
                .map(AuditLogResponse::from)
                .toList();
    }
}
