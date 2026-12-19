package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record PlaceRequest(
        @NotBlank @Size(max = 150) String name,
        @Schema(nullable = true) @Size(max = 255) String address,
        @Schema(nullable = true) @Size(max = 120) String city,
        @Schema(nullable = true) @Size(max = 120) String country,
        @Schema(nullable = true) @Size(max = 2048) String website,
        @Schema(nullable = true) @Size(max = 40) String phone,
        @Schema(nullable = true) @Size(max = 20) String zip,
        @Schema(nullable = true) @Size(max = 2000) String description,
        @NotNull UUID categoryId
) {
}
