package org.example.netflux.movie.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.example.netflux.movie.dto.MovieDetails;
import org.example.netflux.movie.dto.MovieSummary;
import org.example.netflux.movie.dto.SearchRequest;
import org.example.netflux.movie.service.MovieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/{id}")
    public MovieDetails getById(@PathVariable Long id) {
        return movieService.findById(id);
    }

    @GetMapping("/batch")
    public List<MovieSummary> batch(@RequestParam @NotEmpty @Size(max = 100) List<Long> ids) {
        return movieService.findBatch(ids);
    }

    @GetMapping("/popular")
    public List<MovieSummary> popular(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return movieService.findPopular(limit);
    }

    @GetMapping("/latest")
    public List<MovieSummary> latest(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return movieService.findLatest(limit);
    }

    @GetMapping("/search")
    public List<MovieSummary> search(@Valid SearchRequest request) {
        return movieService.search(request.title(), request.genre(), request.limit());
    }
}
