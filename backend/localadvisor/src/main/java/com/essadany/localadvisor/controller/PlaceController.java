package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.PageResponse;
import com.essadany.localadvisor.dto.PlaceRequest;
import com.essadany.localadvisor.dto.PlaceResponse;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.PlaceService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
public class PlaceController {
    private final PlaceService placeService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @SecurityRequirements
    public PageResponse<PlaceResponse> getPlaces(@RequestParam(required = false) UUID categoryId,
                                                 @RequestParam(required = false) String q,
                                                 @RequestParam(required = false) String city,
                                                 @RequestParam(required = false) String country,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size,
                                                 @RequestParam(defaultValue = "createdAt,desc") String sort) {
        Page<Place> result = placeService.getPlaces(categoryId, q, city, country, page, size, sort);
        return new PageResponse<>(result.map(DtoMapper::toResponse).getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), sort);
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    public PlaceResponse getPlace(@PathVariable UUID id) {
        Place place = placeService.getPlaceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + id + " not found"));
        return DtoMapper.toResponse(place);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PlaceResponse> createPlace(@Valid @RequestBody PlaceRequest request, Authentication authentication) {
        Place created = placeService.createPlace(toPlace(request), request.categoryId(), currentUserService.requireUser(authentication));
        return ResponseEntity.created(URI.create("/api/v1/places/" + created.getId())).body(DtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public PlaceResponse updatePlace(@PathVariable UUID id, @Valid @RequestBody PlaceRequest request, Authentication authentication) {
        Place updated = placeService.updatePlace(id, toPlace(request), request.categoryId(), currentUserService.requireUser(authentication));
        return DtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deletePlace(@PathVariable UUID id, Authentication authentication) {
        placeService.deletePlace(id, currentUserService.requireUser(authentication));
        return ResponseEntity.noContent().build();
    }

    private Place toPlace(PlaceRequest request) {
        Place place = new Place();
        place.setName(request.name());
        place.setAddress(request.address());
        place.setCity(request.city());
        place.setCountry(request.country());
        place.setWebsite(request.website());
        place.setPhone(request.phone());
        place.setZip(request.zip());
        place.setDescription(request.description());
        return place;
    }
}
