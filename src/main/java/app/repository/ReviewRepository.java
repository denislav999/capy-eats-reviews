package app.repository;

import app.model.Review;
import app.web.dto.KitchenRatingResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findAllByKitchenIdOrderByCreatedAtDesc(UUID kitchenId);

    Optional<Review> findByIdAndAuthorId(UUID reviewId, UUID authorId);

    Optional<Review> findByIdAndKitchenId(UUID reviewId, UUID kitchenId);

    List<Review> findAllByAuthorIdOrderByCreatedAtDesc(UUID authorId);

    @Query("""
            SELECT new app.web.dto.KitchenRatingResponse(r.kitchenId, AVG(r.rating), COUNT(r))
            FROM Review r
            GROUP BY r.kitchenId
            """)
    List<KitchenRatingResponse> getKitchenRatings();
}
