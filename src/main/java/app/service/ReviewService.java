package app.service;

import app.web.dto.CreateReviewRequest;
import app.web.dto.ReviewResponse;
import app.model.Review;
import app.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Transactional
    public ReviewResponse createReview(UUID kitchenId, CreateReviewRequest request) {
        String comment = request.comment();
        Review review = new Review(
                kitchenId,
                request.authorId(),
                request.rating(),
                comment == null || comment.isBlank() ? null : comment.strip()
        );

        Review savedReview = reviewRepository.save(review);
        log.info("Created review {} for kitchen {}", savedReview.getId(), kitchenId);
        return toResponse(savedReview);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForKitchen(UUID kitchenId) {
        return reviewRepository.findAllByKitchenIdOrderByCreatedAtDesc(kitchenId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getKitchenId(),
                review.getAuthorId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
