package com.essadany.localadvisor.dto;

import java.time.Instant;
import java.util.UUID;

public record ImageResponse(
        UUID id,
        String url,
        UUID placeId,
        UUID userId,
        Instant createdAt
) {
}
