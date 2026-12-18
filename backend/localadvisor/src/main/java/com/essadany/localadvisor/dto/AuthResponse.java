package com.essadany.localadvisor.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record AuthResponse(
        @Schema(requiredMode = REQUIRED) String token,
        @Schema(requiredMode = REQUIRED) String tokenType,
        @Schema(requiredMode = REQUIRED) long expiresIn
) {

    public static AuthResponse bearer(String token, long expiresIn) {
        return new AuthResponse(token, "Bearer", expiresIn);
    }
}
