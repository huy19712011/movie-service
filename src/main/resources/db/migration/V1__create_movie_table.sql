CREATE TABLE movie (
    id            BIGINT PRIMARY KEY,
    title         VARCHAR(255),
    vote_average  DOUBLE PRECISION,
    vote_count    INTEGER,
    release_date  DATE,
    revenue       BIGINT,
    runtime       INTEGER,
    backdrop_path VARCHAR(255),
    budget        BIGINT,
    homepage      VARCHAR(255),
    overview      TEXT,
    popularity    DOUBLE PRECISION,
    poster_path   VARCHAR(255),
    genres        TEXT[],
    themes        TEXT[]
);
