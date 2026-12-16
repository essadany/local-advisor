package com.essadany.localadvisor.dto;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID placeId,
        UserSummary author,
        String content,
        Integer rating,
        Instant createdAt,
        Instant updatedAt
) {
}
