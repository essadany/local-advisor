package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.ImageRequest;
import com.essadany.localadvisor.dto.ImageResponse;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Image;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.ImageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {
    private final ImageService imageService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @SecurityRequirements
    public List<ImageResponse> getImages(
            @RequestParam(required = false) UUID placeId,
            @RequestParam(required = false) UUID userId) {
        return imageService.getImages(placeId, userId).stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    public ImageResponse getImage(@PathVariable UUID id) {
        Image image = imageService.getImageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image " + id + " not found"));
        return DtoMapper.toResponse(image);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ImageResponse> createImage(@Valid @RequestBody ImageRequest request, Authentication authentication) {
        Image created = imageService.createImage(request.placeId(), currentUserService.requireUser(authentication), request.imageUrl());
        return ResponseEntity.created(URI.create("/api/v1/images/" + created.getId())).body(DtoMapper.toResponse(created));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteImage(@PathVariable UUID id, Authentication authentication) {
        imageService.deleteImage(id, currentUserService.requireUser(authentication));
        return ResponseEntity.noContent().build();
    }
}
