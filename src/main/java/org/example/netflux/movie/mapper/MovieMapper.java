package org.example.netflux.movie.mapper;

import org.example.netflux.movie.dto.MovieDetails;
import org.example.netflux.movie.dto.MovieSummary;
import org.example.netflux.movie.entity.Movie;

import java.util.List;
import java.util.Objects;

public class MovieMapper {

    private MovieMapper() {
    }

    public static MovieSummary toSummary(Movie movie) {
        return new MovieSummary(
                movie.getId(),
                movie.getTitle(),
                movie.getPosterPath(),
                movie.getBackdropPath(),
                movie.getVoteAverage(),
                movie.getReleaseDate(),
                nonNullList(movie.getGenres())
        );
    }

    public static MovieDetails toDetails(Movie movie) {
        return new MovieDetails(
                movie.getId(),
                movie.getTitle(),
                movie.getVoteAverage(),
                movie.getVoteCount(),
                movie.getReleaseDate(),
                movie.getRevenue(),
                movie.getRuntime(),
                movie.getBackdropPath(),
                movie.getBudget(),
                movie.getHomepage(),
                movie.getOverview(),
                movie.getPopularity(),
                movie.getPosterPath(),
                nonNullList(movie.getGenres()),
                nonNullList(movie.getThemes())
        );
    }

    private static List<String> nonNullList(List<String> values) {
        return Objects.isNull(values) ? List.of() : values;
    }
}
