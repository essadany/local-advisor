package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Image;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImageRepository extends JpaRepository<Image, UUID> {
    @Override
    @EntityGraph(attributePaths = {"user", "place"})
    List<Image> findAll();

    @Override
    @EntityGraph(attributePaths = {"user", "place"})
    Optional<Image> findById(UUID id);

    @EntityGraph(attributePaths = {"user", "place"})
    List<Image> findAllByPlace(Place place);

    @EntityGraph(attributePaths = {"user", "place"})
    List<Image> findAllByUser(User user);

    boolean existsByPlaceAndUrl(Place place, String url);
}
