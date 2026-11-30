package app.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReviewRequest(
        @NotNull
        UUID authorId,
        @NotNull
        @Size(min = 1, max = 5)
        Integer rating,
        @Size(max = 500) String comment
) {
}