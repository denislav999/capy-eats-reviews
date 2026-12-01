package app.repository;

import app.model.Review;
import app.web.dto.KitchenRatingResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:reviews-test.properties")
class ReviewRepositoryTest {

    @Autowired
    private ReviewRepository reviews;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void scopesLookupsToThePersistedAuthorOrKitchen() {
        UUID kitchen = UUID.randomUUID();
        UUID anotherKitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        UUID anotherAuthor = UUID.randomUUID();

        UUID ownReview = reviews.saveAndFlush(new Review(kitchen, author, 5, "Excellent meal")).getId();
        UUID sameKitchen = reviews.saveAndFlush(new Review(kitchen, anotherAuthor, 4, null)).getId();
        UUID sameAuthor = reviews.saveAndFlush(new Review(anotherKitchen, author, 2, null)).getId();
        entityManager.clear();

        assertThat(ownReview).isNotNull();
        assertThat(reviews.findByIdAndAuthorId(ownReview, author)).map(Review::getId).contains(ownReview);
        assertThat(reviews.findByIdAndAuthorId(ownReview, anotherAuthor)).isEmpty();
        assertThat(reviews.findByIdAndKitchenId(ownReview, kitchen)).map(Review::getId).contains(ownReview);
        assertThat(reviews.findByIdAndKitchenId(ownReview, anotherKitchen)).isEmpty();
        assertThat(reviews.findAllByKitchenIdOrderByCreatedAtDesc(kitchen))
                .extracting(Review::getId)
                .containsExactlyInAnyOrder(ownReview, sameKitchen);
        assertThat(reviews.findAllByAuthorIdOrderByCreatedAtDesc(author))
                .extracting(Review::getId)
                .containsExactlyInAnyOrder(ownReview, sameAuthor);
    }

    @Test
    void groupsPersistedRatingsByKitchen() {
        UUID kitchen = UUID.randomUUID();
        UUID anotherKitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        assertThat(reviews.getKitchenRatings()).isEmpty();

        reviews.saveAndFlush(new Review(kitchen, author, 5, null));
        reviews.saveAndFlush(new Review(kitchen, UUID.randomUUID(), 4, null));
        reviews.saveAndFlush(new Review(anotherKitchen, author, 2, null));
        entityManager.clear();

        assertThat(reviews.getKitchenRatings()).containsExactlyInAnyOrder(
                new KitchenRatingResponse(kitchen, 4.5, 2),
                new KitchenRatingResponse(anotherKitchen, 2.0, 1)
        );
    }

    @Test
    void preventsPersistingAnOutOfRangeRating() {
        Review invalidReview = new Review(UUID.randomUUID(), UUID.randomUUID(), 0, null);

        ConstraintViolationException exception = assertThrows(ConstraintViolationException.class,
                () -> reviews.saveAndFlush(invalidReview));

        assertThat(exception.getConstraintViolations())
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("rating");
    }
}
