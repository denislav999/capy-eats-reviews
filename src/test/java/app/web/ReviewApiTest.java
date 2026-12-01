package app.web;

import app.repository.ReviewRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:reviews-test.properties")
class ReviewApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ReviewRepository reviews;

    @BeforeEach
    void clearReviews() {
        reviews.deleteAllInBatch();
    }

    @Test
    void createsReviewsAndListsThemWithinTheirKitchenAndAuthorScopes() throws Exception {
        UUID kitchen = UUID.randomUUID();
        UUID otherKitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        UUID otherAuthor = UUID.randomUUID();
        UUID firstReview = createReview(kitchen, author, 5);
        UUID sameKitchen = createReview(kitchen, otherAuthor, 2);
        UUID sameAuthor = createReview(otherKitchen, author, 4);

        mvc.perform(get("/kitchens/{id}/reviews", kitchen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(containsInAnyOrder(firstReview.toString(), sameKitchen.toString())))
                .andExpect(jsonPath("$[*].kitchenId").value(contains(kitchen.toString(), kitchen.toString())));

        mvc.perform(get("/users/{id}/reviews", author))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(containsInAnyOrder(firstReview.toString(), sameAuthor.toString())))
                .andExpect(jsonPath("$[*].authorId").value(contains(author.toString(), author.toString())));
    }

    @Test
    void validatesCreateAndUpdatePayloads() throws Exception {
        UUID kitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        mvc.perform(post("/kitchens/{id}/reviews", kitchen)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": 6, "comment": "%s"}
                                """.formatted("x".repeat(501))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").value(hasItems(
                        startsWith("authorId:"), startsWith("rating:"), startsWith("comment:"))));

        mvc.perform(get("/kitchens/{id}/reviews", kitchen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        UUID review = createReview(kitchen, author, 5);
        mvc.perform(put("/users/{authorId}/reviews/{reviewId}", author, review)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").value(hasItems(startsWith("rating:"))));

        mvc.perform(get("/users/{id}/reviews", author))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating").value(5));
    }

    @Test
    void updatesAndDeletesReviewsOnlyWithinTheirAuthorScope() throws Exception {
        UUID kitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        UUID otherAuthor = UUID.randomUUID();
        UUID review = createReview(kitchen, author, 5);
        String path = "/users/{authorId}/reviews/{reviewId}";
        String edit = """
                {"rating": 3, "comment": " "}
                """;

        mvc.perform(put(path, otherAuthor, review).contentType(MediaType.APPLICATION_JSON).content(edit))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(delete(path, otherAuthor, review))
                .andExpect(status().isNotFound());

        mvc.perform(put(path, author, review).contentType(MediaType.APPLICATION_JSON).content(edit))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(review.toString()))
                .andExpect(jsonPath("$.rating").value(3))
                .andExpect(jsonPath("$.comment").doesNotExist());
        mvc.perform(get("/kitchens/{id}/reviews", kitchen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating").value(3));

        mvc.perform(delete(path, author, review))
                .andExpect(status().isNoContent());
        mvc.perform(get("/users/{id}/reviews", author))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deletesReviewsOnlyWithinTheirKitchenScopeAndUpdatesRatingSummaries() throws Exception {
        UUID kitchen = UUID.randomUUID();
        UUID otherKitchen = UUID.randomUUID();
        UUID author = UUID.randomUUID();
        UUID review = createReview(kitchen, author, 4);
        UUID otherReview = createReview(kitchen, UUID.randomUUID(), 5);
        createReview(otherKitchen, author, 2);
        String path = "/kitchens/{kitchenId}/reviews/{reviewId}";

        mvc.perform(delete(path, otherKitchen, review))
                .andExpect(status().isNotFound());
        mvc.perform(get("/reviews/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].kitchenId").value(containsInAnyOrder(kitchen.toString(), otherKitchen.toString())))
                .andExpect(jsonPath("$[?(@.kitchenId == '%s')].averageRating", kitchen).value(contains(4.5)))
                .andExpect(jsonPath("$[?(@.kitchenId == '%s')].reviewCount", kitchen).value(contains(2)));

        mvc.perform(delete(path, kitchen, review))
                .andExpect(status().isNoContent());
        mvc.perform(get("/kitchens/{id}/reviews", kitchen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(contains(otherReview.toString())));
        mvc.perform(get("/reviews/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.kitchenId == '%s')].reviewCount", kitchen).value(contains(1)));
    }

    private UUID createReview(UUID kitchen, UUID author, int rating) throws Exception {
        var result = mvc.perform(post("/kitchens/{id}/reviews", kitchen)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"authorId": "%s", "rating": %d, "comment": "  A good meal  "}
                                """.formatted(author, rating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kitchenId").value(kitchen.toString()))
                .andExpect(jsonPath("$.authorId").value(author.toString()))
                .andExpect(jsonPath("$.rating").value(rating))
                .andExpect(jsonPath("$.comment").value("A good meal"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();
        return UUID.fromString(JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
    }
}
