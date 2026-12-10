package com.wovenreviews.preflight.domain.proposal.dto;

import com.wovenreviews.preflight.domain.proposal.Proposal;
import com.wovenreviews.preflight.domain.proposal.ProposalStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProposalResponse(
        UUID id,
        UUID rfpId,
        String rfpTitle,
        UUID createdById,
        String createdByName,
        ProposalStatus status,
        String rejectionReason,
        /**
         * Highest discount percentage across all line items. Clients can use this to know whether
         * the proposal is in the approval-required zone (>= 20%).
         */
        BigDecimal maxDiscountPct,
        /** Sum of (unitPrice * (1 - discountPct) * quantity) across all items. */
        BigDecimal totalValue,
        List<ProposalItemResponse> items,
        Instant createdAt,
        Instant updatedAt) {

    public static ProposalResponse from(Proposal proposal) {
        List<ProposalItemResponse> itemResponses =
                proposal.getItems().stream().map(ProposalItemResponse::from).toList();

        BigDecimal maxDiscount = proposal.getItems().stream()
                .map(i -> i.getDiscountPct())
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal total = itemResponses.stream()
                .map(ProposalItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProposalResponse(
                proposal.getId(),
                proposal.getRfp().getId(),
                proposal.getRfp().getTitle(),
                proposal.getCreatedBy().getId(),
                proposal.getCreatedBy().getName(),
                proposal.getStatus(),
                proposal.getRejectionReason(),
                maxDiscount,
                total,
                itemResponses,
                proposal.getCreatedAt(),
                proposal.getUpdatedAt());
    }
}
