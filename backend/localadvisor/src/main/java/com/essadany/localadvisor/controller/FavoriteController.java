package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.FavoriteRequest;
import com.essadany.localadvisor.dto.PlaceResponse;
import com.essadany.localadvisor.model.Favorite;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/{userId}/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @Operation(operationId = "getUserFavorites")
    public List<PlaceResponse> getFavorites(@PathVariable UUID userId, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, userId);
        return favoriteService.getFavoritePlaces(userId).stream().map(DtoMapper::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "addUserFavorite")
    public ResponseEntity<PlaceResponse> addFavorite(@PathVariable UUID userId, @Valid @RequestBody FavoriteRequest request, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, userId);
        Favorite created = favoriteService.addFavorite(userId, request.placeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toResponse(created.getPlace()));
    }

    @DeleteMapping("/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(operationId = "removeUserFavorite")
    public ResponseEntity<Void> removeFavorite(@PathVariable UUID userId, @PathVariable UUID placeId, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, userId);
        favoriteService.removeFavorite(userId, placeId);
        return ResponseEntity.noContent().build();
    }
}
