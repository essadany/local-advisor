package com.essadany.localadvisor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ImageRequest(
        @NotNull UUID placeId,
        @NotNull UUID userId,
        @NotBlank String imageUrl
) {
}
