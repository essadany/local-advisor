package com.essadany.localadvisor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record PlaceRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 255) String address,
        @Size(max = 120) String city,
        @Size(max = 120) String country,
        @Size(max = 2048) String website,
        @Size(max = 40) String phone,
        @Size(max = 20) String zip,
        @Size(max = 2000) String description,
        @NotNull UUID categoryId
) {
}
