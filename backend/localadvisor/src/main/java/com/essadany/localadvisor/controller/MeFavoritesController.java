package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.FavoriteRequest;
import com.essadany.localadvisor.dto.PlaceResponse;
import com.essadany.localadvisor.model.Favorite;
import com.essadany.localadvisor.model.User;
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
@RequestMapping("/api/v1/users/me/favorites")
@RequiredArgsConstructor
public class MeFavoritesController {
    private final FavoriteService favoriteService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @Operation(operationId = "getMyFavorites")
    public List<PlaceResponse> getFavorites(Authentication authentication) {
        User current = currentUserService.requireUser(authentication);
        return favoriteService.getFavoritePlaces(current.getId()).stream().map(DtoMapper::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "addMyFavorite")
    public ResponseEntity<PlaceResponse> addFavorite(@Valid @RequestBody FavoriteRequest request, Authentication authentication) {
        User current = currentUserService.requireUser(authentication);
        Favorite created = favoriteService.addFavorite(current.getId(), request.placeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toResponse(created.getPlace()));
    }

    @DeleteMapping("/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(operationId = "removeMyFavorite")
    public ResponseEntity<Void> removeFavorite(@PathVariable UUID placeId, Authentication authentication) {
        User current = currentUserService.requireUser(authentication);
        favoriteService.removeFavorite(current.getId(), placeId);
        return ResponseEntity.noContent().build();
    }
}
