package org.example.netflux.movie.service;

import org.example.netflux.movie.dto.MovieDetails;
import org.example.netflux.movie.dto.MovieSummary;
import org.example.netflux.movie.entity.Movie;
import org.example.netflux.movie.exceptions.MovieNotFoundException;
import org.example.netflux.movie.mapper.MovieMapper;
import org.example.netflux.movie.repository.MovieRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.example.netflux.movie.repository.MovieSpecifications.hasGenre;
import static org.example.netflux.movie.repository.MovieSpecifications.titleContains;

@Service
public class MovieService {

    private static final Sort POPULAR_SORT = Sort.by(
            Sort.Order.desc("voteCount").nullsLast(),
            Sort.Order.desc("id"));

    private static final Sort LATEST_SORT = Sort.by(
            Sort.Order.desc("releaseDate").nullsLast(),
            Sort.Order.desc("id"));

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public MovieDetails findById(Long id) {
        return movieRepository.findById(id)
                .map(MovieMapper::toDetails)
                .orElseThrow(() -> new MovieNotFoundException(List.of(id)));
    }

    public List<MovieSummary> findBatch(List<Long> ids) {
        var requestedIds = ids.stream()
                .distinct()
                .toList();

        var movies = movieRepository.findAllByIdIn(requestedIds);

        var foundIds = movies.stream()
                .map(Movie::getId)
                .collect(Collectors.toSet());

        var missingIds = missingIds(requestedIds, foundIds);
        if (!missingIds.isEmpty()) {
            throw new MovieNotFoundException(missingIds);
        }

        return movies.stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> findPopular(int limit) {
        return findSummaries(PageRequest.of(0, limit, POPULAR_SORT));
    }

    public List<MovieSummary> findLatest(int limit) {
        return findSummaries(PageRequest.of(0, limit, LATEST_SORT));
    }

    public List<MovieSummary> search(String title, String genre, int limit) {
        return movieRepository.findAll(
                        titleContains(title).and(hasGenre(genre)),
                        PageRequest.of(0, limit, Sort.by("id")))
                .getContent()
                .stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    private List<MovieSummary> findSummaries(PageRequest pageRequest) {
        return movieRepository.findAll(pageRequest)
                .getContent()
                .stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    private List<Long> missingIds(List<Long> requestedIds, Set<Long> foundIds) {
        return requestedIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();
    }
}
