package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record ReviewResponse(
        @Schema(requiredMode = REQUIRED) UUID id,
        @Schema(requiredMode = REQUIRED) UUID placeId,
        @Schema(requiredMode = REQUIRED) UserSummary author,
        @Schema(requiredMode = REQUIRED) String content,
        @Schema(requiredMode = REQUIRED) Integer rating,
        @Schema(requiredMode = REQUIRED) Instant createdAt,
        @Schema(requiredMode = REQUIRED) Instant updatedAt
) {
}
