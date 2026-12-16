package com.essadany.localadvisor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ImageRequest(
        @NotNull UUID placeId,
        @NotBlank @Size(max = 2048) String imageUrl
) {
}
