package com.wovenreviews.preflight.domain.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records who did what, to which entity, and when.
 *
 * <p>Every high-stakes mutation in {@code RfpService} and {@code ProposalService} calls
 * {@link #record} explicitly. The explicitness is intentional: it makes the audit contract
 * visible in the service layer rather than hidden in an interceptor.
 *
 * <p>Each call runs in its own transaction ({@code REQUIRES_NEW}) so an audit failure can be
 * logged and swallowed without rolling back the business operation it describes.
 */
@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLogService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * @param entityType  "RFP" or "PROPOSAL"
     * @param entityId    PK of the entity
     * @param action      what happened (CREATED, STATUS_CHANGED, ITEM_ADDED, …)
     * @param actorId     UUID of the user who triggered the change (nullable)
     * @param actorName   display name of that user (nullable)
     * @param changes     arbitrary key/value snapshot serialised to JSON; may be null
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(
            String entityType,
            UUID entityId,
            String action,
            UUID actorId,
            String actorName,
            Map<String, Object> changes) {
        AuditLog entry = new AuditLog();
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setAction(action);
        entry.setActorId(actorId);
        entry.setActorName(actorName);
        if (changes != null) {
            try {
                entry.setChanges(objectMapper.writeValueAsString(changes));
            } catch (JsonProcessingException e) {
                log.warn(
                        "Failed to serialise audit changes for {}/{} action={}: {}",
                        entityType,
                        entityId,
                        action,
                        e.getMessage());
            }
        }
        auditLogRepository.save(entry);
    }
}
