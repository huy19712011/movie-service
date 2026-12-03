package org.example.netflux.movie.repository;

import org.example.netflux.movie.entity.Movie;
import org.example.netflux.movie.util.LikePatternUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.Objects;

public class MovieSpecifications {

    private MovieSpecifications() {
    }

    public static Specification<Movie> titleContains(String title) {
        return (root, query, cb) ->
                Objects.isNull(title) ? cb.conjunction() :
                cb.like(cb.lower(root.get("title")),
                        "%" + LikePatternUtils.escape(title.toLowerCase(Locale.ROOT)) + "%",
                        '\\');
    }

    public static Specification<Movie> hasGenre(String genre) {
        return (root, query, cb) ->
                Objects.isNull(genre) ? cb.conjunction() :
                cb.greaterThan(cb.function("array_position", Integer.class,
                        root.get("genres"), cb.literal(genre.toLowerCase(Locale.ROOT))), 0);
    }
}
