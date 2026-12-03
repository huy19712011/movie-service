package org.example.netflux.movie;

import org.example.netflux.movie.dto.MovieDetails;
import org.example.netflux.movie.dto.MovieSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop"})
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
@Sql(scripts = "/sql/insert-movies.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/delete-movies.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class MovieApiTest {

    private static final ParameterizedTypeReference<List<MovieSummary>> SUMMARY_LIST =
            new ParameterizedTypeReference<>() {};

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should return movie details by ID")
    void shouldReturnMovieDetailsById() {
        var movie = restTestClient.get()
                .uri("/api/movies/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody(MovieDetails.class)
                .returnResult()
                .getResponseBody();

        assertThat(movie.title()).isEqualTo("The Dark Knight");
        assertThat(movie.themes()).containsExactly("hero");
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when movie ID does not exist")
    void shouldReturn404WhenMovieNotFound() {
        var problem = getProblem(404, "/api/movies/{id}", 999);

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getTitle()).isEqualTo("Movie Not Found");
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when movie ID is not numeric")
    void shouldReturn400WhenMovieIdNotNumeric() {
        var problem = getProblem(400, "/api/movies/{id}", "abc");

        assertThat(problem.getStatus()).isEqualTo(400);
    }

    @Test
    @DisplayName("Should return summaries for batch IDs")
    void shouldReturnSummariesForBatchIds() {
        var movies = getSummaries("/api/movies/batch?ids={ids}", "1,2");

        assertThat(idsOf(movies)).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    @DisplayName("Should de-duplicate batch IDs")
    void shouldDeduplicateBatchIds() {
        var movies = getSummaries("/api/movies/batch?ids={ids}", "1,1,2");

        assertThat(movies).hasSize(2);
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when any batch ID is missing")
    void shouldReturn404WhenAnyBatchIdMissing() {
        var problem = getProblem(404, "/api/movies/batch?ids={ids}", "1,999");

        assertThat(problem.getTitle()).isEqualTo("Movie Not Found");
    }

    @Test
    @DisplayName("Should return 400 when batch IDs are empty")
    void shouldReturn400WhenBatchIdsEmpty() {
        getProblem(400, "/api/movies/batch?ids={ids}", "");
    }

    @Test
    @DisplayName("Should return 400 when batch IDs parameter is missing")
    void shouldReturn400WhenBatchIdsMissing() {
        getProblem(400, "/api/movies/batch");
    }

    @Test
    @DisplayName("Should return 400 when a batch ID is not numeric")
    void shouldReturn400WhenBatchIdNotNumeric() {
        getProblem(400, "/api/movies/batch?ids={ids}", "1,abc");
    }

    @Test
    @DisplayName("Should return 400 when batch exceeds 100 IDs")
    void shouldReturn400WhenBatchExceedsMaxIds() {
        var ids = LongStream.rangeClosed(1, 101)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));

        getProblem(400, "/api/movies/batch?ids={ids}", ids);
    }

    @Test
    @DisplayName("Should sort popular movies by vote count descending")
    void shouldSortPopularByVoteCountDesc() {
        var movies = getSummaries("/api/movies/popular?limit={limit}", 2);

        assertThat(idsOf(movies)).containsExactly(1L, 6L);
    }

    @Test
    @DisplayName("Should break popular ties by ID descending")
    void shouldBreakPopularTiesByIdDesc() {
        var movies = getSummaries("/api/movies/popular?limit={limit}", 4);

        assertThat(idsOf(movies)).containsExactly(1L, 6L, 5L, 2L);
    }

    @Test
    @DisplayName("Should return 20 popular movies by default")
    void shouldUseDefaultLimitOf20ForPopular() {
        var movies = getSummaries("/api/movies/popular");

        assertThat(movies).hasSize(20);
    }

    @Test
    @DisplayName("Should return 400 when popular limit is out of range")
    void shouldReturn400WhenPopularLimitOutOfRange() {
        getProblem(400, "/api/movies/popular?limit={limit}", 0);
        getProblem(400, "/api/movies/popular?limit={limit}", -1);
        getProblem(400, "/api/movies/popular?limit={limit}", 101);
    }

    @Test
    @DisplayName("Should sort latest movies by release date descending and break ties by ID")
    void shouldSortLatestByReleaseDateDescAndIdDesc() {
        var movies = getSummaries("/api/movies/latest?limit={limit}", 3);

        assertThat(idsOf(movies)).containsExactly(6L, 5L, 4L);
    }

    @Test
    @DisplayName("Should cap latest results at 100")
    void shouldCapLatestAt100() {
        var movies = getSummaries("/api/movies/latest?limit={limit}", 100);

        assertThat(movies).hasSize(100);
    }

    @Test
    @DisplayName("Should return 400 when latest limit is out of range")
    void shouldReturn400WhenLatestLimitOutOfRange() {
        getProblem(400, "/api/movies/latest?limit={limit}", 0);
        getProblem(400, "/api/movies/latest?limit={limit}", 101);
    }

    @Test
    @DisplayName("Should search by partial case-insensitive title")
    void shouldSearchByPartialCaseInsensitiveTitle() {
        var movies = getSummaries("/api/movies/search?title={title}", "DARK");

        assertThat(idsOf(movies)).containsExactly(1L, 2L);
    }

    @Test
    @DisplayName("Should search by exact case-insensitive genre")
    void shouldSearchByExactCaseInsensitiveGenre() {
        var movies = getSummaries("/api/movies/search?genre={genre}", "DRAMA");

        assertThat(idsOf(movies)).containsExactly(1L, 4L);
    }

    @Test
    @DisplayName("Should combine title and genre with AND logic")
    void shouldCombineTitleAndGenreWithAnd() {
        var movies = getSummaries("/api/movies/search?title={title}&genre={genre}", "dark", "drama");

        assertThat(idsOf(movies)).containsExactly(1L);
    }

    @Test
    @DisplayName("Should return 400 when search has no title or genre")
    void shouldReturn400WhenSearchHasNoTitleOrGenre() {
        getProblem(400, "/api/movies/search");
    }

    @Test
    @DisplayName("Should treat blank search parameters as absent")
    void shouldTreatBlankSearchParamsAsAbsent() {
        var movies = getSummaries("/api/movies/search?title={title}&genre={genre}", " ", "drama");

        assertThat(idsOf(movies)).containsExactly(1L, 4L);
        getProblem(400, "/api/movies/search?title={title}", " ");
    }

    @Test
    @DisplayName("Should escape LIKE wildcards in title search")
    void shouldEscapeLikeWildcardsInTitle() {
        var percent = getSummaries("/api/movies/search?title={title}", "%");
        var underscore = getSummaries("/api/movies/search?title={title}", "_");

        assertThat(idsOf(percent)).containsExactly(3L);
        assertThat(idsOf(underscore)).containsExactly(4L);
    }

    @Test
    @DisplayName("Should ignore director parameter in search")
    void shouldIgnoreDirectorParameter() {
        var movies = getSummaries("/api/movies/search?title={title}&director={director}", "dark", "x");

        assertThat(idsOf(movies)).containsExactly(1L, 2L);
        getProblem(400, "/api/movies/search?director={director}", "x");
    }

    @Test
    @DisplayName("Should return 20 search results by default")
    void shouldUseDefaultLimitOf20ForSearch() {
        var movies = getSummaries("/api/movies/search?genre={genre}", "bulk");

        assertThat(movies).hasSize(20);
    }

    @Test
    @DisplayName("Should return 400 when search limit is out of range")
    void shouldReturn400WhenSearchLimitOutOfRange() {
        getProblem(400, "/api/movies/search?genre={genre}&limit={limit}", "drama", 0);
    }

    private List<MovieSummary> getSummaries(String uri, Object... uriVars) {
        return restTestClient.get()
                .uri(uri, uriVars)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SUMMARY_LIST)
                .returnResult()
                .getResponseBody();
    }

    private ProblemDetail getProblem(int status, String uri, Object... uriVars) {
        return restTestClient.get()
                .uri(uri, uriVars)
                .exchange()
                .expectStatus().isEqualTo(status)
                .expectBody(ProblemDetail.class)
                .returnResult()
                .getResponseBody();
    }

    private List<Long> idsOf(List<MovieSummary> movies) {
        return movies.stream()
                .map(MovieSummary::id)
                .toList();
    }
}
