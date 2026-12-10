package com.wovenreviews.preflight.domain.proposal.dto;

import com.wovenreviews.preflight.domain.proposal.ProposalItem;
import java.math.BigDecimal;
import java.util.UUID;

public record ProposalItemResponse(
        UUID id,
        String description,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal discountPct,
        BigDecimal lineTotal) {

    public static ProposalItemResponse from(ProposalItem item) {
        BigDecimal effectivePrice =
                item.getUnitPrice().multiply(BigDecimal.ONE.subtract(item.getDiscountPct()));
        BigDecimal lineTotal = effectivePrice.multiply(BigDecimal.valueOf(item.getQuantity()));
        return new ProposalItemResponse(
                item.getId(),
                item.getDescription(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getDiscountPct(),
                lineTotal);
    }
}
