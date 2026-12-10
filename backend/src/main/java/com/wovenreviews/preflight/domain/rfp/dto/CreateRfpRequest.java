package com.wovenreviews.preflight.domain.rfp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateRfpRequest(
        @NotBlank String title,
        String description,
        @NotBlank String customerName,
        @NotNull UUID createdById) {}
