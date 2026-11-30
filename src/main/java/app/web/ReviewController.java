package app.web;


import app.web.dto.CreateReviewRequest;
import app.web.dto.ReviewResponse;
import app.service.ReviewService;
import app.web.dto.UpdateReviewRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
}