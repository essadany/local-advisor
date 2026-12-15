package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Favorite;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

    void deleteByUserAndPlace(User user, Place place);

    Iterable<Favorite> findAllByUser(User user);

    boolean existsByUserAndPlace(User user, Place place);
}
