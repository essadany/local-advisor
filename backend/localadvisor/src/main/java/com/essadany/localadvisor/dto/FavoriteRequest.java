package com.essadany.localadvisor.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record FavoriteRequest(@NotNull UUID placeId) {
}
