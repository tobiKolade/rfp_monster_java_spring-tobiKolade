package com.wovenreviews.preflight.domain.rfp.dto;

import com.wovenreviews.preflight.domain.rfp.Rfp;
import com.wovenreviews.preflight.domain.rfp.RfpStatus;
import java.time.Instant;
import java.util.UUID;

public record RfpResponse(
        UUID id,
        String title,
        String description,
        String customerName,
        RfpStatus status,
        UUID createdById,
        String createdByName,
        Instant createdAt,
        Instant updatedAt) {

    public static RfpResponse from(Rfp rfp) {
        return new RfpResponse(
                rfp.getId(),
                rfp.getTitle(),
                rfp.getDescription(),
                rfp.getCustomerName(),
                rfp.getStatus(),
                rfp.getCreatedBy().getId(),
                rfp.getCreatedBy().getName(),
                rfp.getCreatedAt(),
                rfp.getUpdatedAt());
    }
}
