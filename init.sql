-- ================================
-- Database Initialization Script
-- ================================

-- Drop existing tables if re-running init
DROP TABLE IF EXISTS auth_token CASCADE;
DROP TABLE IF EXISTS media_entry CASCADE;
DROP TABLE IF EXISTS app_user CASCADE;
DROP TABLE IF EXISTS genre CASCADE;
DROP TABLE IF EXISTS media_type CASCADE;

-- ================================
-- ENUM Tables
-- ================================
CREATE TABLE genre (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO genre (name) VALUES
                             ('ACTION'),
                             ('ADVENTURE'),
                             ('COMEDY'),
                             ('DRAMA'),
                             ('FANTASY'),
                             ('THRILLER'),
                             ('SCI_FI'),
                             ('HORROR'),
                             ('ROMANCE'),
                             ('DOCUMENTARY'),
                             ('ANIMATION');

CREATE TABLE media_type (
                            id SERIAL PRIMARY KEY,
                            name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO media_type (name) VALUES
                                  ('MOVIE'),
                                  ('SERIES'),
                                  ('GAME');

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
-- MediaEntry Table
-- ================================
CREATE TABLE media_entry (
                             id BIGSERIAL PRIMARY KEY,
                             title VARCHAR(255) NOT NULL,
                             description TEXT,
                             release_date DATE,
                             genre_id INT REFERENCES genre(id) ON DELETE SET NULL,
                             media_type_id INT REFERENCES media_type(id) ON DELETE SET NULL,
                             created_by UUID REFERENCES app_user(id) ON DELETE CASCADE,
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ================================
-- AuthToken Table
-- ================================
CREATE TABLE auth_token (
                            id BIGSERIAL PRIMARY KEY,
                            user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
                            token VARCHAR(255) NOT NULL UNIQUE,
                            expires_at TIMESTAMP NOT NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ================================
-- Test Users
-- ================================
INSERT INTO app_user (username, password_hash)
VALUES
    ('testuser1', '$2a$12$KIXxPfAQKPbPbpPPpPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0'), -- password: test123
    ('testuser2', '$2a$12$KIXxPfAQKPbPbpPPpPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0'), -- password: test123
    ('admin',     '$2a$12$KIXxPfAQKPbPbpPPpPpPpeZZ0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0Z0');  -- password: test123
