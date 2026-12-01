package app.web;


import app.web.dto.CreateReviewRequest;
import app.web.dto.KitchenRatingResponse;
import app.web.dto.ReviewResponse;
import app.service.ReviewService;
import app.web.dto.UpdateReviewRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/kitchens/{kitchenId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable("kitchenId") UUID kitchenId,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        return reviewService.createReview(kitchenId, request);
    }

    @GetMapping("/kitchens/{kitchenId}/reviews")
    public List<ReviewResponse> getReviewsForKitchen(
            @PathVariable("kitchenId") UUID kitchenId
    ) {
        return reviewService.getReviewsForKitchen(kitchenId);
    }

    @PutMapping("/users/{authorId}/reviews/{reviewId}")
    public ReviewResponse updateReview(
            @PathVariable("authorId") UUID authorId,
            @PathVariable("reviewId") UUID reviewId,
            @Valid @RequestBody UpdateReviewRequest request
    ) {
        return reviewService.updateReview(authorId, reviewId, request);
    }

    @DeleteMapping("/users/{authorId}/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReviewByAuthor(
            @PathVariable("authorId") UUID authorId,
            @PathVariable("reviewId") UUID reviewId
    ) {
        reviewService.deleteReviewByAuthor(authorId, reviewId);
    }

    @DeleteMapping("/kitchens/{kitchenId}/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReviewByKitchen(
            @PathVariable("kitchenId") UUID kitchenId,
            @PathVariable("reviewId") UUID reviewId
    ) {
        reviewService.deleteReviewByKitchen(kitchenId, reviewId);
    }

    @GetMapping("/reviews/ratings")
    public List<KitchenRatingResponse> getKitchenRatings() {
        return reviewService.getKitchenRatings();
    }

    @GetMapping("/users/{authorId}/reviews")
    public List<ReviewResponse> getReviewsByAuthor(
            @PathVariable("authorId") UUID authorId
    ) {
        return reviewService.getReviewsByAuthor(authorId);
    }
}