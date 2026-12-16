package com.essadany.localadvisor.service;

import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.repository.CategoryRepository;
import com.essadany.localadvisor.repository.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PlaceService {
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;

    public Place createPlace(Place place, UUID categoryId) {
        place.setCategory(resolveCategory(categoryId));
        return placeRepository.save(place);
    }

    @Transactional(readOnly = true)
    public List<Place> getAllPlaces() {
        return placeRepository.findAll();
    }

    public Place updatePlace(UUID id, Place update, UUID categoryId) {
        Place existing = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + id + " not found"));
        existing.setName(update.getName());
        existing.setAddress(update.getAddress());
        existing.setCity(update.getCity());
        existing.setCountry(update.getCountry());
        existing.setWebsite(update.getWebsite());
        existing.setPhone(update.getPhone());
        existing.setZip(update.getZip());
        existing.setDescription(update.getDescription());
        existing.setCategory(resolveCategory(categoryId));
        return placeRepository.save(existing);
    }

    public void deletePlace(UUID id) {
        placeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Place> getPlaceById(UUID placeId) {
        return placeRepository.findById(placeId);
    }

    private Category resolveCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + categoryId + " not found"));
    }
}
