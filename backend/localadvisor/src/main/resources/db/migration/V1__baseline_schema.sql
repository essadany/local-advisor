-- Baseline schema for LocalAdvisor (ADR 0004). V1 is immutable once applied.
-- Flyway CE is forward-only: rollback in dev = drop schema / restore dump;
-- in prod = restore backup or ship a compensating V2 (no undo).
-- Existing non-empty DBs: baseline-on-migrate marks V1 as applied and skips it,
-- so the constraints/indexes below are NOT applied there; normalize them with a
-- dedicated migration before relying on ddl-auto=validate.

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS categories (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    icon VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS places (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(120),
    country VARCHAR(120),
    website VARCHAR(2048),
    phone VARCHAR(40),
    zip VARCHAR(20),
    description VARCHAR(2000),
    rating_avg NUMERIC(2,1),
    rating_count INTEGER NOT NULL DEFAULT 0,
    source VARCHAR(40) NOT NULL DEFAULT 'USER',
    external_id VARCHAR(120),
    category_id UUID NOT NULL REFERENCES categories(id),
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_places_rating_avg CHECK (rating_avg IS NULL OR (rating_avg >= 0 AND rating_avg <= 5)),
    CONSTRAINT ck_places_rating_count CHECK (rating_count >= 0),
    CONSTRAINT uk_places_source_external_id UNIQUE (source, external_id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id UUID PRIMARY KEY,
    content VARCHAR(2000) NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    place_id UUID NOT NULL REFERENCES places(id) ON DELETE CASCADE,
    CONSTRAINT uk_reviews_user_place UNIQUE (user_id, place_id)
);

CREATE TABLE IF NOT EXISTS favorites (
    id UUID PRIMARY KEY,
    date_added TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    place_id UUID NOT NULL REFERENCES places(id) ON DELETE CASCADE,
    CONSTRAINT uk_favorites_user_place UNIQUE (user_id, place_id)
);

CREATE TABLE IF NOT EXISTS images (
    id UUID PRIMARY KEY,
    url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    place_id UUID NOT NULL REFERENCES places(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_places_category_id ON places(category_id);
CREATE INDEX IF NOT EXISTS idx_places_city ON places(city);
CREATE INDEX IF NOT EXISTS idx_places_created_by ON places(created_by);
CREATE INDEX IF NOT EXISTS idx_reviews_place_id ON reviews(place_id);
CREATE INDEX IF NOT EXISTS idx_favorites_place_id ON favorites(place_id);
CREATE INDEX IF NOT EXISTS idx_images_place_id ON images(place_id);
CREATE INDEX IF NOT EXISTS idx_images_user_id ON images(user_id);