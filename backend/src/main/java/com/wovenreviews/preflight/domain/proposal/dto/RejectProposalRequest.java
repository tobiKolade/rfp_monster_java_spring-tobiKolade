package com.wovenreviews.preflight.domain.proposal.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectProposalRequest(@NotBlank String reason) {}
