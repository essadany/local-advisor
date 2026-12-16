package com.essadany.localadvisor.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PlaceResponse(
        UUID id,
        String name,
        String address,
        String city,
        String country,
        String website,
        String phone,
        String zip,
        String description,
        BigDecimal ratingAvg,
        Integer ratingCount,
        CategoryResponse category,
        Instant createdAt,
        Instant updatedAt
) {
}
