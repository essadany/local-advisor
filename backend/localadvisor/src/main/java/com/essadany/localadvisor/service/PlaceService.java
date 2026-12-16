package com.essadany.localadvisor.service;

import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.CategoryRepository;
import com.essadany.localadvisor.repository.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PlaceService {
    private static final Set<String> ALLOWED_SORT = Set.of("name", "city", "country", "createdAt", "updatedAt", "ratingAvg");
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;

    public Place createPlace(Place place, UUID categoryId, User creator) {
        place.setCategory(resolveCategory(categoryId));
        place.setCreatedBy(creator);
        return placeRepository.save(place);
    }

    @Transactional(readOnly = true)
    public List<Place> getAllPlaces() {
        return placeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Place> getPlaces(UUID categoryId, String q, String city, String country, int page, int size, String sort) {
        return placeRepository.search(emptyToNull(categoryId), emptyToNull(q), emptyToNull(city), emptyToNull(country), pageable(page, size, sort));
    }

    public Place updatePlace(UUID id, Place update, UUID categoryId, User currentUser) {
        Place existing = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + id + " not found"));
        requireOwnerOrAdmin(currentUser, existing);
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

    public void deletePlace(UUID id, User currentUser) {
        Place existing = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + id + " not found"));
        requireOwnerOrAdmin(currentUser, existing);
        placeRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public Optional<Place> getPlaceById(UUID placeId) {
        return placeRepository.findById(placeId);
    }

    private Category resolveCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + categoryId + " not found"));
    }

    private void requireOwnerOrAdmin(User currentUser, Place place) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        if (place.getCreatedBy() == null || !place.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You cannot modify this place");
        }
    }

    private Pageable pageable(int page, int size, String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return PageRequest.of(safePage, safeSize, parseSort(sort));
    }

    private Sort parseSort(String sort) {
        String value = (sort == null || sort.isBlank()) ? "createdAt,desc" : sort.trim();
        String[] parts = value.split(",", 2);
        String property = parts[0].trim();
        if (!ALLOWED_SORT.contains(property)) {
            throw new IllegalArgumentException("Unsupported sort field: " + property);
        }
        Sort.Direction direction = parts.length > 1 ? Sort.Direction.fromString(parts[1].trim()) : Sort.Direction.ASC;
        return Sort.by(direction, property);
    }

    private UUID emptyToNull(UUID value) {
        return value;
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
