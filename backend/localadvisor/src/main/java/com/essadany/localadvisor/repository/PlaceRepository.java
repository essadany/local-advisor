package com.essadany.localadvisor.repository;

import com.essadany.localadvisor.model.Place;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @EntityGraph(attributePaths = "category")
    Optional<Place> findFirstByName(String name);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Place p
            where (:categoryId is null or p.category.id = :categoryId)
              and (:city is null or lower(p.city) = lower(cast(:city as string)))
              and (:country is null or lower(p.country) = lower(cast(:country as string)))
              and (:q is null or lower(p.name) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.description) like lower(concat('%', cast(:q as string), '%'))
                   or lower(p.address) like lower(concat('%', cast(:q as string), '%')))
            """)
    Page<Place> search(@Param("categoryId") UUID categoryId,
                       @Param("q") String q,
                       @Param("city") String city,
                       @Param("country") String country,
                       Pageable pageable);
}
