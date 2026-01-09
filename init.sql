-- Reihenfolge: zuerst abhängige Tabellen
DROP TABLE IF EXISTS rating_like CASCADE;
DROP TABLE IF EXISTS rating CASCADE;
DROP TABLE IF EXISTS auth_token CASCADE;
DROP TABLE IF EXISTS media_entry_genres CASCADE;
DROP TABLE IF EXISTS favorite CASCADE;
DROP TABLE IF EXISTS media_entries CASCADE;
DROP TABLE IF EXISTS app_user CASCADE;

DROP TYPE IF EXISTS genre CASCADE;
DROP TYPE IF EXISTS media_type CASCADE;

-- ==============================================
--  ENUM: Genre & MediaType
-- ==============================================
CREATE TYPE genre AS ENUM (
    'ACTION',
    'ADVENTURE',
    'COMEDY',
    'DRAMA',
    'FANTASY',
    'THRILLER',
    'SCI_FI',
    'HORROR',
    'ROMANCE',
    'DOCUMENTARY',
    'ANIMATION'
);

CREATE TYPE media_type AS ENUM (
    'MOVIE',
    'SERIES',
    'GAME',
    'BOOK',
    'MUSIC'
);

-- ==============================================
--  User Table
-- ==============================================
CREATE TABLE app_user (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          username VARCHAR(100) NOT NULL UNIQUE,
                          email VARCHAR(150) UNIQUE,
                          password_hash VARCHAR(255) NOT NULL,
                          first_name VARCHAR(100),
                          last_name VARCHAR(100),
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==============================================
--  Media Entries
-- ==============================================
CREATE TABLE media_entries (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               title VARCHAR(255) NOT NULL,
                               description TEXT,
                               media_type media_type NOT NULL,
                               release_year INT,
                               age_restriction INT,
                               created_by UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE
);

-- ==============================================
--  Media ↔ Genres (N:M)
-- ==============================================
CREATE TABLE media_entry_genres (
                                    media_id UUID REFERENCES media_entries(id) ON DELETE CASCADE,
                                    genre genre NOT NULL,
                                    PRIMARY KEY (media_id, genre)
);

-- ==============================================
--  AuthToken Table
-- ==============================================
CREATE TABLE auth_token (
                            user_id UUID REFERENCES app_user(id) PRIMARY KEY,
                            token UUID,
                            expires_at TIMESTAMPTZ NOT NULL
);

-- ==============================================
--  Favorites
-- ==============================================
CREATE TABLE favorite (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          created_by_user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
                          media_id UUID NOT NULL REFERENCES media_entries(id) ON DELETE CASCADE,
                          UNIQUE (created_by_user_id, media_id)
);

-- ==============================================
--  Ratings
-- ==============================================
CREATE TABLE rating (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        created_by UUID NOT NULL
                            REFERENCES app_user(id) ON DELETE CASCADE,

                        media_id UUID NOT NULL
                            REFERENCES media_entries(id) ON DELETE CASCADE,

                        star_value INT NOT NULL CHECK (star_value BETWEEN 1 AND 5),

                        comment TEXT,

    -- Moderation: erst sichtbar nach Bestätigung durch Autor
                        comment_visible BOOLEAN NOT NULL DEFAULT FALSE,

                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Ein User darf ein Medium nur einmal bewerten
CREATE UNIQUE INDEX ux_rating_user_media
    ON rating (created_by, media_id);

-- ==============================================
--  Rating Likes (N:M)
-- ==============================================
CREATE TABLE rating_like (
                             rating_id UUID NOT NULL
                                 REFERENCES rating(id) ON DELETE CASCADE,

                             user_id UUID NOT NULL
                                 REFERENCES app_user(id) ON DELETE CASCADE,

                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                             PRIMARY KEY (rating_id, user_id)
);

-- ==============================================
--  Test User
-- ==============================================
INSERT INTO app_user (username, password_hash)
VALUES
    ('testuser123', '$2a$12$6ZTzJxgsJE.PSozGWbO9BeLuL/bECsRGoPxCQOMHYN8Y1sfzkf0bW');
