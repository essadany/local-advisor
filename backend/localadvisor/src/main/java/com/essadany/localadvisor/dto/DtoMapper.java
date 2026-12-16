package com.essadany.localadvisor.dto;

import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.model.Image;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Review;
import com.essadany.localadvisor.model.User;

public final class DtoMapper {
    private DtoMapper() {
    }

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), category.getIcon());
    }

    public static PlaceResponse toResponse(Place place) {
        return new PlaceResponse(
                place.getId(),
                place.getName(),
                place.getAddress(),
                place.getCity(),
                place.getCountry(),
                place.getWebsite(),
                place.getPhone(),
                place.getZip(),
                place.getDescription(),
                place.getRatingAvg(),
                place.getRatingCount(),
                place.getCategory() != null ? toResponse(place.getCategory()) : null,
                place.getCreatedAt(),
                place.getUpdatedAt()
        );
    }

    public static ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getPlace() != null ? review.getPlace().getId() : null,
                review.getUser() != null ? toSummary(review.getUser()) : null,
                review.getContent(),
                review.getRating(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public static ImageResponse toResponse(Image image) {
        return new ImageResponse(
                image.getId(),
                image.getUrl(),
                image.getPlace() != null ? image.getPlace().getId() : null,
                image.getUser() != null ? image.getUser().getId() : null,
                image.getCreatedAt()
        );
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static UserSummary toSummary(User user) {
        return new UserSummary(user.getId(), user.getName());
    }
}
