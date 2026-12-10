package com.wovenreviews.preflight.domain.proposal.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateProposalRequest(@NotNull UUID rfpId, @NotNull UUID createdById) {}
