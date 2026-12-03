INSERT INTO movie (id, title, vote_average, vote_count, release_date, genres, themes) VALUES
(1, 'The Dark Knight', 9.0, 3000, '2008-07-18', ARRAY['action', 'crime', 'drama'], ARRAY['hero']),
(2, 'Dark Water', 6.5, 500, '2005-03-04', ARRAY['horror'], ARRAY[]::text[]),
(3, '100% Real', 7.0, NULL, NULL, ARRAY['documentary'], ARRAY[]::text[]),
(4, 'Under_score Story', 7.5, 100, '2020-01-01', ARRAY['drama'], ARRAY[]::text[]),
(5, 'Tie One', 5.0, 500, '2024-05-05', ARRAY['comedy'], ARRAY[]::text[]),
(6, 'Tie Two', 5.0, 500, '2024-05-05', ARRAY['comedy'], ARRAY[]::text[]);

INSERT INTO movie (id, title, vote_average, vote_count, release_date, genres, themes)
SELECT 1000 + g, 'Bulk ' || g, 5.0, g, DATE '1950-01-01' + g, ARRAY['bulk'], ARRAY[]::text[]
FROM generate_series(1, 150) AS g;
