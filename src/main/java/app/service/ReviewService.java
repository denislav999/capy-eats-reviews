package app.service;

import app.exception.ReviewNotFoundException;
import app.web.dto.CreateReviewRequest;
import app.web.dto.KitchenRatingResponse;
import app.web.dto.ReviewResponse;
import app.model.Review;
import app.repository.ReviewRepository;
import app.web.dto.UpdateReviewRequest;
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

    @Transactional
    public ReviewResponse updateReview(UUID authorId, UUID reviewId, UpdateReviewRequest request) {
        Review review = reviewRepository.findByIdAndAuthorId(reviewId, authorId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        String comment = request.comment();
        review.edit(
                request.rating(),
                comment == null || comment.isBlank() ? null : comment.strip()
        );

        log.info("Updated review {}", reviewId);
        return toResponse(review);
    }
    @Transactional
    public void deleteReviewByAuthor(UUID authorId, UUID reviewId) {
        Review review = reviewRepository.findByIdAndAuthorId(reviewId, authorId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        reviewRepository.delete(review);
        log.info("Deleted review {} by its author", reviewId);
    }

    @Transactional
    public void deleteReviewByKitchen(UUID kitchenId, UUID reviewId) {
        Review review = reviewRepository.findByIdAndKitchenId(reviewId, kitchenId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        reviewRepository.delete(review);
        log.info("Deleted review {} for kitchen {}", reviewId, kitchenId);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByAuthor(UUID authorId) {
        return reviewRepository.findAllByAuthorIdOrderByCreatedAtDesc(authorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KitchenRatingResponse> getKitchenRatings() {
        return reviewRepository.getKitchenRatings();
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
