package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Schema(nullable = true) @Size(max = 120) String name,
        @Schema(nullable = true) @Email @Size(max = 255) String email
) {
}
