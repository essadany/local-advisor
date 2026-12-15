package com.essadany.localadvisor.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "favorites", indexes = {
        @Index(name = "idx_favorites_place_id", columnList = "place_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_favorites_user_place", columnNames = {"user_id", "place_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Favorite {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @EqualsAndHashCode.Include
    @ToString.Include
    private UUID id;

    @Column(name = "date_added", nullable = false, updatable = false)
    private Instant dateAdded;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    @JsonIgnore
    private Place place;

    @PrePersist
    void onCreate() {
        if (this.dateAdded == null) {
            this.dateAdded = Instant.now();
        }
    }
}
