package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank @Size(max = 120) String name,
        @Schema(nullable = true) @Size(max = 500) String description,
        @Schema(nullable = true) @Size(max = 500) String icon
) {
}
