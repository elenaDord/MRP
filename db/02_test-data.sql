-- ==============================================
--  Test User
-- ==============================================
INSERT INTO app_user (username, password_hash) VALUES
                                                   ('testUser1', '$2a$12$6ZTzJxgsJE.PSozGWbO9BeLuL/bECsRGoPxCQOMHYN8Y1sfzkf0bW'),
                                                   ('testUser2', '$2a$12$6ZTzJxgsJE.PSozGWbO9BeLuL/bECsRGoPxCQOMHYN8Y1sfzkf0bW'),
                                                   ('testUser3', '$2a$12$6ZTzJxgsJE.PSozGWbO9BeLuL/bECsRGoPxCQOMHYN8Y1sfzkf0bW'),
                                                   ('testUser4', '$2a$12$6ZTzJxgsJE.PSozGWbO9BeLuL/bECsRGoPxCQOMHYN8Y1sfzkf0bW');

WITH users AS (
    SELECT id, username
    FROM app_user
    WHERE username LIKE 'testUser%'
),

     media1 AS (
INSERT INTO media_entries (title, description, media_type, release_year, age_restriction, created_by)
SELECT
    'Inception',
    'A mind-bending sci-fi thriller',
    'MOVIE'::media_type,
    2010,
    12,
    id
FROM users WHERE username = 'testUser1'
    RETURNING id, created_by
),

media2 AS (
INSERT INTO media_entries (title, description, media_type, release_year, age_restriction, created_by)
SELECT
    title,
    description,
    media_type::media_type,
    release_year,
    age_restriction,
    u.id
FROM users u,
    (VALUES
    ('The Witcher 3', 'Fantasy RPG', 'GAME', 2015, 18),
    ('Breaking Bad', 'Crime drama series', 'SERIES', 2008, 16)
    ) AS m(title, description, media_type, release_year, age_restriction)
WHERE u.username = 'testUser2'
    RETURNING id, created_by
    ),

    media3 AS (
INSERT INTO media_entries (title, description, media_type, release_year, age_restriction, created_by)
SELECT
    title,
    description,
    media_type::media_type,
    release_year,
    age_restriction,
    u.id
FROM users u,
    (VALUES
    ('Interstellar', 'Space exploration', 'MOVIE', 2014, 12),
    ('Dark', 'Time travel mystery', 'SERIES', 2017, 16),
    ('Dune', 'Epic sci-fi novel', 'MOVIE', 1965, 12)
    ) AS m(title, description, media_type, release_year, age_restriction)
WHERE u.username = 'testUser3'
    RETURNING id, created_by
    ),

    media4 AS (
INSERT INTO media_entries (title, description, media_type, release_year, age_restriction, created_by)
SELECT
    title,
    description,
    media_type::media_type,
    release_year,
    age_restriction,
    u.id
FROM users u,
    (VALUES
    ('The Matrix', 'Reality is an illusion', 'MOVIE', 1999, 16),
    ('Cyberpunk 2077', 'Futuristic RPG', 'GAME', 2020, 18),
    ('Stranger Things', 'Supernatural mystery', 'SERIES', 2016, 12),
    ('Blade Runner', 'Neo-noir sci-fi', 'MOVIE', 1982, 16)
    ) AS m(title, description, media_type, release_year, age_restriction)
WHERE u.username = 'testUser4'
    RETURNING id, created_by
    ),

    media AS (
SELECT * FROM media1
UNION ALL SELECT * FROM media2
UNION ALL SELECT * FROM media3
UNION ALL SELECT * FROM media4
    )

INSERT INTO rating (created_by, media_id, star_value, comment, comment_visible)
SELECT
    created_by,
    id,
    (random() * 4 + 1)::int,
    'Great media!',
    TRUE
FROM media;

INSERT INTO media_entry_genres (media_id, genre)
SELECT id, 'SCI_FI'::genre
FROM media_entries
WHERE title IN ('Inception', 'Interstellar', 'The Matrix', 'Blade Runner');

INSERT INTO media_entry_genres (media_id, genre)
SELECT id, 'FANTASY'::genre
FROM media_entries
WHERE title IN ('The Witcher 3', 'Dune');

INSERT INTO media_entry_genres (media_id, genre)
SELECT id, 'DRAMA'::genre
FROM media_entries
WHERE title IN ('Breaking Bad', 'Dark');

INSERT INTO media_entry_genres (media_id, genre)
SELECT id, 'THRILLER'::genre
FROM media_entries
WHERE title IN ('Stranger Things');

