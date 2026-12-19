package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record PlaceResponse(
        @Schema(requiredMode = REQUIRED) UUID id,
        @Schema(requiredMode = REQUIRED) String name,
        @Schema(requiredMode = REQUIRED, nullable = true) String address,
        @Schema(requiredMode = REQUIRED, nullable = true) String city,
        @Schema(requiredMode = REQUIRED, nullable = true) String country,
        @Schema(requiredMode = REQUIRED, nullable = true) String website,
        @Schema(requiredMode = REQUIRED, nullable = true) String phone,
        @Schema(requiredMode = REQUIRED, nullable = true) String zip,
        @Schema(requiredMode = REQUIRED, nullable = true) String description,
        @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal ratingAvg,
        @Schema(requiredMode = REQUIRED) Integer ratingCount,
        @Schema(requiredMode = REQUIRED) CategoryResponse category,
        @Schema(requiredMode = REQUIRED) Instant createdAt,
        @Schema(requiredMode = REQUIRED) Instant updatedAt
) {
}
