package app.service;

import app.exception.ReviewNotFoundException;
import app.model.Review;
import app.repository.ReviewRepository;
import app.web.dto.CreateReviewRequest;
import app.web.dto.KitchenRatingResponse;
import app.web.dto.ReviewResponse;
import app.web.dto.UpdateReviewRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private final UUID kitchenId = UUID.randomUUID();
    private final UUID authorId = UUID.randomUUID();
    private final UUID reviewId = UUID.randomUUID();

    @Mock
    private ReviewRepository repository;

    private ReviewService service;

    @BeforeEach
    void setUp() {
        service = new ReviewService(repository);
    }

    @Test
    void createsReviewWithTheAssignedKitchenAndTrimmedComment() {
        when(repository.save(any(Review.class))).thenAnswer(call -> call.getArgument(0));

        ReviewResponse response = service.createReview(kitchenId, new CreateReviewRequest(authorId, 5, "  Great food!\t"));

        assertThat(response.kitchenId()).isEqualTo(kitchenId);
        assertThat(response.authorId()).isEqualTo(authorId);
        assertThat(response.rating()).isEqualTo(5);
        assertThat(response.comment()).isEqualTo("Great food!");
        assertThat(response.createdAt()).isNotNull().isEqualTo(response.updatedAt());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = " \t ")
    void createsReviewWithoutAnEmptyComment(String comment) {
        when(repository.save(any(Review.class))).thenAnswer(call -> call.getArgument(0));

        assertThat(service.createReview(kitchenId, new CreateReviewRequest(authorId, 4, comment)).comment()).isNull();
    }

    @Test
    void updatesAnAuthorsReviewAndTrimsTheNewComment() {
        Review review = new Review(kitchenId, authorId, 3, "Original comment");
        when(repository.findByIdAndAuthorId(reviewId, authorId)).thenReturn(Optional.of(review));

        ReviewResponse response = service.updateReview(authorId, reviewId, new UpdateReviewRequest(5, "  Updated\t"));

        assertThat(review.getRating()).isEqualTo(5);
        assertThat(review.getComment()).isEqualTo("Updated");
        assertThat(response.comment()).isEqualTo(review.getComment());
        assertThat(response.rating()).isEqualTo(review.getRating());
        assertThat(response.createdAt()).isEqualTo(review.getCreatedAt());
        assertThat(response.updatedAt()).isEqualTo(review.getUpdatedAt());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = " \t ")
    void clearsAnAuthorsReviewCommentWhenTheReplacementIsEmpty(String comment) {
        Review review = new Review(kitchenId, authorId, 3, "Original comment");
        when(repository.findByIdAndAuthorId(reviewId, authorId)).thenReturn(Optional.of(review));

        assertThat(service.updateReview(authorId, reviewId, new UpdateReviewRequest(4, comment)).comment()).isNull();
        assertThat(review.getComment()).isNull();
    }

    @Test
    void rejectsUpdateWhenTheReviewIsMissingFromTheAuthorsScope() {
        when(repository.findByIdAndAuthorId(reviewId, authorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateReview(authorId, reviewId, new UpdateReviewRequest(4, "Updated")))
                .isInstanceOf(ReviewNotFoundException.class);
    }

    @Test
    void deletesAReviewWithinTheAuthorsScope() {
        Review review = new Review(kitchenId, authorId, 4, null);
        when(repository.findByIdAndAuthorId(reviewId, authorId)).thenReturn(Optional.of(review));

        service.deleteReviewByAuthor(authorId, reviewId);

        verify(repository).delete(review);
    }

    @Test
    void deletesAReviewWithinTheKitchensScope() {
        Review review = new Review(kitchenId, authorId, 4, null);
        when(repository.findByIdAndKitchenId(reviewId, kitchenId)).thenReturn(Optional.of(review));

        service.deleteReviewByKitchen(kitchenId, reviewId);

        verify(repository).delete(review);
    }

    @Test
    void rejectsDeletionWhenTheReviewIsMissingFromTheAuthorsScope() {
        when(repository.findByIdAndAuthorId(reviewId, authorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteReviewByAuthor(authorId, reviewId))
                .isInstanceOf(ReviewNotFoundException.class);
        verify(repository, never()).delete(any(Review.class));
    }

    @Test
    void rejectsDeletionWhenTheReviewIsMissingFromTheKitchensScope() {
        when(repository.findByIdAndKitchenId(reviewId, kitchenId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteReviewByKitchen(kitchenId, reviewId))
                .isInstanceOf(ReviewNotFoundException.class);
        verify(repository, never()).delete(any(Review.class));
    }

    @Test
    void listsKitchenReviewsInRepositoryOrder() {
        List<Review> reviews = List.of(new Review(kitchenId, authorId, 5, "Newer"),
                new Review(kitchenId, UUID.randomUUID(), 3, "Older"));
        when(repository.findAllByKitchenIdOrderByCreatedAtDesc(kitchenId)).thenReturn(reviews);

        assertThat(service.getReviewsForKitchen(kitchenId)).extracting(ReviewResponse::comment)
                .containsExactly("Newer", "Older");
    }

    @Test
    void listsTheAuthorsReviewsAcrossKitchens() {
        UUID secondKitchenId = UUID.randomUUID();
        List<Review> reviews = List.of(new Review(kitchenId, authorId, 5, null),
                new Review(secondKitchenId, authorId, 4, null));
        when(repository.findAllByAuthorIdOrderByCreatedAtDesc(authorId)).thenReturn(reviews);

        assertThat(service.getReviewsByAuthor(authorId)).extracting(ReviewResponse::kitchenId)
                .containsExactly(kitchenId, secondKitchenId);
    }

    @Test
    void returnsKitchenRatingSummaries() {
        var summary = new KitchenRatingResponse(kitchenId, 4.5, 2);
        when(repository.getKitchenRatings()).thenReturn(List.of(summary));

        assertThat(service.getKitchenRatings()).containsExactly(summary);
    }
}
