package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Review;
import com.essadany.localadvisor.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    @Override
    @EntityGraph(attributePaths = {"user", "place"})
    List<Review> findAll();

    @Override
    @EntityGraph(attributePaths = {"user", "place"})
    Optional<Review> findById(UUID id);

    @EntityGraph(attributePaths = {"user", "place"})
    List<Review> findByUserId(UUID userId);

    @EntityGraph(attributePaths = {"user", "place"})
    List<Review> findByPlaceId(UUID placeId);

    boolean existsByUserAndPlace(User user, Place place);
}
