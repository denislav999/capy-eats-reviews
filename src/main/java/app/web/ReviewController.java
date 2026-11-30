package app.web;

import app.web.dto.CreateReviewRequest;
import app.web.dto.ReviewResponse;
import app.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/kitchens/{kitchenId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable("kitchenId") UUID kitchenId,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        return reviewService.createReview(kitchenId, request);
    }

    @GetMapping
    public List<ReviewResponse> getReviewsForKitchen(
            @PathVariable("kitchenId") UUID kitchenId
    ) {
        return reviewService.getReviewsForKitchen(kitchenId);
    }
}