package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.PlaceRequest;
import com.essadany.localadvisor.dto.PlaceResponse;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.PlaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
public class PlaceController {
    private final PlaceService placeService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<PlaceResponse> getPlaces() {
        return placeService.getAllPlaces().stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PlaceResponse getPlace(@PathVariable UUID id) {
        Place place = placeService.getPlaceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + id + " not found"));
        return DtoMapper.toResponse(place);
    }

    @PostMapping
    public ResponseEntity<PlaceResponse> createPlace(@Valid @RequestBody PlaceRequest request) {
        Place created = placeService.createPlace(toPlace(request), request.categoryId(), currentUserService.requireCurrentUser());
        return ResponseEntity.created(URI.create("/api/v1/places/" + created.getId())).body(DtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public PlaceResponse updatePlace(@PathVariable UUID id, @Valid @RequestBody PlaceRequest request) {
        Place updated = placeService.updatePlace(id, toPlace(request), request.categoryId(), currentUserService.requireCurrentUser());
        return DtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(@PathVariable UUID id) {
        placeService.deletePlace(id, currentUserService.requireCurrentUser());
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
