package com.essadany.localadvisor.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ReviewRequest(
        @NotNull UUID placeId,
        @NotBlank @Size(max = 2000) String content,
        @NotNull @Min(1) @Max(5) Integer rating
) {
}
