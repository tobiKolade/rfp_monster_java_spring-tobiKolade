package com.wovenreviews.preflight.domain.audit;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    List<AuditLog> findByEntityTypeAndEntityIdOrderByOccurredAtDesc(String entityType, UUID entityId);

    List<AuditLog> findByActorIdOrderByOccurredAtDesc(UUID actorId);

    List<AuditLog> findAllByOrderByOccurredAtDesc();
}
