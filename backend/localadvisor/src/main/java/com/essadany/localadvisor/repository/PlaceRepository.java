package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Place;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlaceRepository extends JpaRepository<Place, UUID> {
    @Override
    @EntityGraph(attributePaths = "category")
    List<Place> findAll();

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Place> findById(UUID id);

    @EntityGraph(attributePaths = "category")
    List<Place> findByCategoryId(UUID categoryId);
}
