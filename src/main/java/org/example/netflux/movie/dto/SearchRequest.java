package org.example.netflux.movie.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Objects;

public record SearchRequest(String title,
                            String genre,
                            @Min(1) @Max(100) Integer limit) {

    private static final int DEFAULT_LIMIT = 20;

    public SearchRequest {
        title = blankToNull(title);
        genre = blankToNull(genre);
        limit = Objects.requireNonNullElse(limit, DEFAULT_LIMIT);
    }

    @AssertTrue(message = "At least one of title or genre is required")
    public boolean isAtLeastOnePresent() {
        return Objects.nonNull(title) || Objects.nonNull(genre);
    }

    private static String blankToNull(String value) {
        return Objects.isNull(value) || value.isBlank() ? null : value;
    }
}
