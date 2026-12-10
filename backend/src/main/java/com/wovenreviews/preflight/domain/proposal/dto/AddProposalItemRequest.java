package com.wovenreviews.preflight.domain.proposal.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record AddProposalItemRequest(
        @NotBlank String description,
        @NotNull @Positive BigDecimal unitPrice,
        @Min(1) int quantity,
        @NotNull @DecimalMin("0.0000") @DecimalMax("1.0000") BigDecimal discountPct) {}
