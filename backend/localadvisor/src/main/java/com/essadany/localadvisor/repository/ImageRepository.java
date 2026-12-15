package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Image;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ImageRepository extends JpaRepository<Image, UUID> {
    Iterable<Image> findAllByPlace(Place place);
    Iterable<Image> findAllByUser(User user);
    void deleteByPlace(Place place);
    void deleteByUser(User user);
}
