package com.essadany.localadvisor.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "places", indexes = {
        @Index(name = "idx_places_category_id", columnList = "category_id"),
        @Index(name = "idx_places_city", columnList = "city"),
        @Index(name = "idx_places_created_by", columnList = "created_by")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_places_source_external_id", columnNames = {"source", "external_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Place extends AuditableEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @EqualsAndHashCode.Include
    @ToString.Include
    private UUID id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @Size(max = 255)
    @Column(length = 255)
    private String address;

    @Size(max = 120)
    @Column(length = 120)
    private String city;

    @Size(max = 120)
    @Column(length = 120)
    private String country;

    @Size(max = 2048)
    @Column(length = 2048)
    private String website;

    @Size(max = 40)
    @Column(length = 40)
    private String phone;

    @Size(max = 20)
    @Column(length = 20)
    private String zip;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    /**
     * Aggregated rating derived from reviews. Not user-editable through public API.
     */
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    @Column(name = "rating_avg", precision = 2, scale = 1)
    private BigDecimal ratingAvg;

    @Column(name = "rating_count", nullable = false)
    @Builder.Default
    private Integer ratingCount = 0;

    @Size(max = 40)
    @Column(nullable = false, length = 40)
    @Builder.Default
    private String source = "USER";

    @Size(max = 120)
    @Column(name = "external_id", length = 120)
    private String externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnore
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    @JsonIgnore
    private User createdBy;

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Image> images = new ArrayList<>();

    @OneToMany(mappedBy = "place", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Favorite> favorites = new ArrayList<>();

    @PrePersist
    void applyDefaults() {
        if (this.source == null || this.source.isBlank()) {
            this.source = "USER";
        }
        if (this.ratingCount == null) {
            this.ratingCount = 0;
        }
    }
}
