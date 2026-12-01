package app.web.dto;

import java.util.UUID;

public record KitchenRatingResponse(UUID kitchenId, double averageRating, long reviewCount) {
}
