-- ================================
--  CLEAN & RERUN-SAFE INITIALIZER
-- ================================

-- Reihenfolge beachten (erst Tabellen, dann ENUM-Typen)
DROP TABLE IF EXISTS auth_token CASCADE;
DROP TABLE IF EXISTS media_entry_genres CASCADE;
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
--  Haupttabelle: media_entries
-- ==============================================
CREATE TABLE media_entries (
                               media_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               title VARCHAR(255) NOT NULL,
                               description TEXT,
                               media_type media_type NOT NULL,
                               release_date TIMESTAMP,
                               age_restriction INT,
                               created_by UUID NOT NULL,
                               creation_date TIMESTAMP DEFAULT now()
);

-- ==============================================
--  Zwischentabelle für N:M-Beziehung
-- ==============================================
CREATE TABLE media_entry_genres (
                                    media_id UUID REFERENCES media_entries(media_id) ON DELETE CASCADE,
                                    genre genre NOT NULL,
                                    PRIMARY KEY (media_id, genre)
);

-- ================================
-- User Table
-- ================================
CREATE TABLE app_user (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          username VARCHAR(100) NOT NULL UNIQUE,
                          email VARCHAR(150) UNIQUE,
                          password_hash VARCHAR(255) NOT NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ================================
-- AuthToken Table
-- ================================
CREATE TABLE auth_token (
                            user_id UUID REFERENCES app_user(id) PRIMARY KEY,
                            token UUID,
                            expires_at TIMESTAMPTZ NOT NULL
);

-- ================================
-- Test Users
-- ================================
INSERT INTO app_user (username, password_hash)
VALUES
    ('testuser1', '$2a$12$KIXxPfAQKPbPbpPPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0'),
    ('testuser2', '$2a$12$KIXxPfAQKPbPbpPPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0'),
    ('admin',     '$2a$12$KIXxPfAQKPbPbpPPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0');
