package app.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @NotNull
        @Size(min = 1, max = 5)
        Integer rating,
        @Size(max = 500)
        String comment
) {
}